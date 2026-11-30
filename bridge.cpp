#include <jni.h>
#include <dlfcn.h>
#include <android/log.h>
#include <algorithm>
#include <cstdint>
#include <cstring>
#include <string>
#include <vector>
#include <map>
#include <cstdarg>
#include "libretro.h"
#include "pet_state.h"
#include "enhancements.h"
namespace {
void* handle=nullptr; bool loaded=false, initialized=false; std::string err, directory, romPath;
std::vector<uint8_t> rom; std::vector<int16_t> audio; std::vector<jint> video(240*160,0xff000000);
std::vector<retro_memory_descriptor> memoryMaps;
unsigned mask=0; retro_pixel_format format=RETRO_PIXEL_FORMAT_0RGB1555; double fps=59.7275, rate=32768;
std::map<std::string,std::string> options;
#define CORE(F) decltype(&retro_##F) F##_p=nullptr
CORE(init); CORE(deinit); CORE(api_version); CORE(set_environment); CORE(set_video_refresh); CORE(set_audio_sample); CORE(set_audio_sample_batch); CORE(set_input_poll); CORE(set_input_state); CORE(get_system_info); CORE(get_system_av_info); CORE(load_game); CORE(unload_game); CORE(run); CORE(reset); CORE(get_memory_data); CORE(get_memory_size); CORE(serialize_size); CORE(serialize); CORE(unserialize); CORE(set_controller_port_device);
#undef CORE
void logger(enum retro_log_level, const char* fmt, ...) { va_list args; va_start(args,fmt); __android_log_vprint(ANDROID_LOG_INFO,"PET-mGBA",fmt,args); va_end(args); }
bool env(unsigned cmd,void* data) {
 switch(cmd) {
 case RETRO_ENVIRONMENT_GET_CAN_DUPE: *static_cast<bool*>(data)=true; return true;
 case RETRO_ENVIRONMENT_SET_PIXEL_FORMAT: { auto p=*static_cast<retro_pixel_format*>(data); if(p!=RETRO_PIXEL_FORMAT_0RGB1555&&p!=RETRO_PIXEL_FORMAT_RGB565&&p!=RETRO_PIXEL_FORMAT_XRGB8888)return false; format=p;return true; }
 case RETRO_ENVIRONMENT_GET_SYSTEM_DIRECTORY: case RETRO_ENVIRONMENT_GET_SAVE_DIRECTORY: case RETRO_ENVIRONMENT_GET_CORE_ASSETS_DIRECTORY: *static_cast<const char**>(data)=directory.c_str();return true;
 case RETRO_ENVIRONMENT_GET_LOG_INTERFACE: static_cast<retro_log_callback*>(data)->log=logger;return true;
 case RETRO_ENVIRONMENT_GET_VARIABLE_UPDATE: *static_cast<bool*>(data)=false;return true;
 case RETRO_ENVIRONMENT_GET_CORE_OPTIONS_VERSION: *static_cast<unsigned*>(data)=0;return true;
 case RETRO_ENVIRONMENT_SET_VARIABLES: { auto* p=static_cast<retro_variable*>(data); if(!p)return false; for(;p->key&&p->value;++p){std::string s=p->value;auto n=s.find("; ");if(n!=std::string::npos){s=s.substr(n+2);options[p->key]=s.substr(0,s.find('|'));}} return true; }
 case RETRO_ENVIRONMENT_GET_VARIABLE: {auto* p=static_cast<retro_variable*>(data); auto it=options.find(p->key);p->value=it==options.end()?nullptr:it->second.c_str();return it!=options.end();}
 case RETRO_ENVIRONMENT_GET_LANGUAGE: *static_cast<unsigned*>(data)=RETRO_LANGUAGE_ENGLISH;return true;
 case RETRO_ENVIRONMENT_GET_INPUT_BITMASKS: return false;
 case RETRO_ENVIRONMENT_SET_MEMORY_MAPS: {auto* m=static_cast<const retro_memory_map*>(data);memoryMaps.clear();if(!m||!m->descriptors||m->num_descriptors>256)return false;memoryMaps.assign(m->descriptors,m->descriptors+m->num_descriptors);return true;}
 case RETRO_ENVIRONMENT_SET_INPUT_DESCRIPTORS: case RETRO_ENVIRONMENT_SET_CONTROLLER_INFO: case RETRO_ENVIRONMENT_SET_SUPPORT_NO_GAME: case RETRO_ENVIRONMENT_SET_GEOMETRY: case RETRO_ENVIRONMENT_SET_PERFORMANCE_LEVEL: return true;
 default:return false;
 }
}
void vid(const void* data,unsigned w,unsigned h,size_t pitch){if(!data||!w||!h||w>1024||h>1024)return; for(unsigned y=0;y<160;y++){auto* line=static_cast<const uint8_t*>(data)+(y*h/160)*pitch;for(unsigned x=0;x<240;x++){unsigned sx=x*w/240;unsigned r,g,b;if(format==RETRO_PIXEL_FORMAT_XRGB8888){uint32_t p;memcpy(&p,line+sx*4,4);r=(p>>16)&255;g=(p>>8)&255;b=p&255;}else{uint16_t p;memcpy(&p,line+sx*2,2);r=((p>>(format==RETRO_PIXEL_FORMAT_RGB565?11:10))&31)*255/31;g=((p>>5)&(format==RETRO_PIXEL_FORMAT_RGB565?63:31))*255/(format==RETRO_PIXEL_FORMAT_RGB565?63:31);b=(p&31)*255/31;}video[y*240+x]=static_cast<jint>(0xff000000u|(r<<16)|(g<<8)|b);}}}
void sample(int16_t l,int16_t r){if(audio.size()<32768){audio.push_back(l);audio.push_back(r);}}
size_t batch(const int16_t* p,size_t frames){size_t n=std::min(frames*2,32768-audio.size());audio.insert(audio.end(),p,p+n);return frames;}
void poll(){}
int16_t input(unsigned port,unsigned device,unsigned index,unsigned id){return port==0&&(device&RETRO_DEVICE_MASK)==RETRO_DEVICE_JOYPAD&&index==0&&id<16&&((mask>>id)&1)?1:0;}
std::string str(JNIEnv* e,jstring s){if(!s)return {};const char* p=e->GetStringUTFChars(s,nullptr);std::string result=p?p:"";if(p)e->ReleaseStringUTFChars(s,p);return result;}
void closeCore(){if(loaded){unload_game_p();loaded=false;}if(initialized){deinit_p();initialized=false;}if(handle){dlclose(handle);handle=nullptr;}rom.clear();audio.clear();options.clear();memoryMaps.clear();mask=0;}
}
#define JNI(name) Java_com_battlenetworkds_player_Core_##name
extern "C" JNIEXPORT jstring JNICALL JNI(open)(JNIEnv* e,jclass,jstring lib,jstring dir,jstring path,jbyteArray bytes){closeCore();err.clear();format=RETRO_PIXEL_FORMAT_0RGB1555;directory=str(e,dir);romPath=str(e,path);std::fill(video.begin(),video.end(),static_cast<jint>(0xff000000));handle=dlopen(str(e,lib).c_str(),RTLD_NOW|RTLD_LOCAL);if(!handle)return e->NewStringUTF(dlerror());
#define LOAD(F) F##_p=reinterpret_cast<decltype(F##_p)>(dlsym(handle,"retro_"#F));if(!F##_p){closeCore();return e->NewStringUTF("Missing retro_"#F);}
LOAD(init);LOAD(deinit);LOAD(api_version);LOAD(set_environment);LOAD(set_video_refresh);LOAD(set_audio_sample);LOAD(set_audio_sample_batch);LOAD(set_input_poll);LOAD(set_input_state);LOAD(get_system_info);LOAD(get_system_av_info);LOAD(load_game);LOAD(unload_game);LOAD(run);LOAD(reset);LOAD(get_memory_data);LOAD(get_memory_size);LOAD(serialize_size);LOAD(serialize);LOAD(unserialize);LOAD(set_controller_port_device);
#undef LOAD
if(api_version_p()!=RETRO_API_VERSION){closeCore();return e->NewStringUTF("Incompatible libretro API");}set_environment_p(env);set_video_refresh_p(vid);set_audio_sample_p(sample);set_audio_sample_batch_p(batch);set_input_poll_p(poll);set_input_state_p(input);init_p();initialized=true;retro_system_info si{};get_system_info_p(&si);rom.resize(e->GetArrayLength(bytes));e->GetByteArrayRegion(bytes,0,rom.size(),reinterpret_cast<jbyte*>(rom.data()));retro_game_info gi{};gi.path=romPath.c_str();gi.data=si.need_fullpath?nullptr:rom.data();gi.size=si.need_fullpath?0:rom.size();if(!load_game_p(&gi)){closeCore();return e->NewStringUTF("mGBA rejected ROM");}loaded=true;set_controller_port_device_p(0,RETRO_DEVICE_JOYPAD);retro_system_av_info av{};get_system_av_info_p(&av);fps=av.timing.fps;rate=av.timing.sample_rate;return nullptr;}
extern "C" JNIEXPORT void JNICALL JNI(close)(JNIEnv*,jclass){closeCore();}
extern "C" JNIEXPORT jdouble JNICALL JNI(fps)(JNIEnv*,jclass){return fps;}
extern "C" JNIEXPORT jint JNICALL JNI(rate)(JNIEnv*,jclass){return static_cast<jint>(rate+0.5);}
static int readRam(uint32_t address,unsigned count);
static bool writeGauge(uint16_t expected,uint16_t value){
 constexpr uint32_t address=0x020352a0u;
 for(const auto& d:memoryMaps){if(d.start!=0x02000000u||!d.ptr||(d.flags&RETRO_MEMDESC_CONST)||address-d.start>d.len||2>d.len-(address-d.start))continue;
  auto* p=static_cast<uint8_t*>(d.ptr)+d.offset+address-d.start;
  if((unsigned(p[0])|(unsigned(p[1])<<8))!=expected)return false;
  p[0]=value&255;p[1]=value>>8;return true;
 }return false;
}
extern "C" JNIEXPORT void JNICALL JNI(frame)(JNIEnv* e,jclass,jint keys,jintArray pixels,jint gaugeMultiplier){
 if(!loaded)return;mask=keys;audio.clear();
 if(gaugeMultiplier>=2&&gaugeMultiplier<=4){auto before=pet::readBn6(readRam);run_p();auto after=pet::readBn6(readRam);int value=pet::fasterGauge(before,after,gaugeMultiplier);if(value>=0)writeGauge(static_cast<uint16_t>(after.data[14]),static_cast<uint16_t>(value));}else run_p();
 e->SetIntArrayRegion(pixels,0,video.size(),video.data());
}
extern "C" JNIEXPORT jint JNICALL JNI(sound)(JNIEnv* e,jclass,jshortArray dest){size_t n=std::min(audio.size(),static_cast<size_t>(e->GetArrayLength(dest)));e->SetShortArrayRegion(dest,0,n,audio.data());return n;}
extern "C" JNIEXPORT jbyteArray JNICALL JNI(save)(JNIEnv* e,jclass,jboolean state){if(!loaded)return nullptr;size_t n=state?serialize_size_p():get_memory_size_p(RETRO_MEMORY_SAVE_RAM);if(!n||n>64*1024*1024)return nullptr;std::vector<uint8_t> b(n);if(state){if(!serialize_p(b.data(),n))return nullptr;}else{auto* p=get_memory_data_p(RETRO_MEMORY_SAVE_RAM);if(!p)return nullptr;memcpy(b.data(),p,n);}auto a=e->NewByteArray(n);e->SetByteArrayRegion(a,0,n,reinterpret_cast<jbyte*>(b.data()));return a;}
extern "C" JNIEXPORT jboolean JNICALL JNI(restore)(JNIEnv* e,jclass,jbyteArray a,jboolean state){if(!loaded||!a)return false;size_t n=e->GetArrayLength(a);if(!n||n>64*1024*1024)return false;std::vector<uint8_t> b(n);e->GetByteArrayRegion(a,0,n,reinterpret_cast<jbyte*>(b.data()));if(state)return unserialize_p(b.data(),n);auto* p=get_memory_data_p(RETRO_MEMORY_SAVE_RAM);size_t cap=get_memory_size_p(RETRO_MEMORY_SAVE_RAM);if(!p||n>cap)return false;memset(p,0xff,cap);memcpy(p,b.data(),n);return true;}

// Bounded mapped RAM reads; gauge writes are separately guarded above.
static int readRam(uint32_t address,unsigned count){
 if(!loaded||count<1||count>4)return -1;
 uint32_t base=(address>=0x02000000u&&address<0x02040000u)?0x02000000u:(address>=0x03000000u&&address<0x03008000u)?0x03000000u:0;if(!base)return -1;
 for(const auto& d:memoryMaps){if(d.start!=base||!d.ptr||address-d.start>d.len||count>d.len-(address-d.start))continue;
  const uint8_t* p=static_cast<const uint8_t*>(d.ptr)+d.offset+address-d.start;uint32_t n=0;for(unsigned i=0;i<count;i++)n|=static_cast<uint32_t>(p[i])<<(8*i);return static_cast<int>(n);}
 return -1;
}
extern "C" JNIEXPORT jintArray JNICALL JNI(petSnapshot)(JNIEnv* e,jclass){
 // Java gates this reader on both exact BN6 hashes before calling.
 auto s=pet::readBn6(readRam);std::array<jint,150> data{};
 std::copy(s.data.begin(),s.data.end(),data.begin());
 auto a=e->NewIntArray(data.size());if(a)e->SetIntArrayRegion(a,0,data.size(),data.data());return a;
}
