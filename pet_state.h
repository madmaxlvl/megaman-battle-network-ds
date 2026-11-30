#pragma once
#include <array>
#include <cstdint>
// Exact BN6 USA revisions only. A runtime supplies a bounded read callback;
// no writes, guessed offsets for other versions, or emulator-specific types.
namespace pet {
struct State {
    // Existing Android indices 0..11 stay stable. New fields are appended.
    std::array<int,18> data{};
};
template<class Read> State readBn6(Read read) {
    State s; auto& d=s.data; d.fill(-1); d[0]=0;
    d[2]=read(0x02001b80u,1); int ptr=read(0x020093b0u,4);
    if((ptr>=0x02000000&&ptr<0x02040000)||(ptr>=0x03000000&&ptr<0x03008000))d[1]=read(static_cast<uint32_t>(ptr),1);
    d[8]=read(0x02034881u,1);d[9]=read(0x02035292u,1);d[10]=read(0x0200df25u,1);
    if(d[1]==0x28||d[1]==0x48)d[0]=1;
    else if(d[1]==4&&d[2]==0x18&&d[10]>=0&&(d[10]&1))d[0]=1;
    else if(d[1]==4&&(d[2]==8||d[2]==12)&&d[8]==8&&d[9]>0)d[0]=2;
    // Avoid reporting stale or uninitialized data on title / game-over screens.
    if(d[1]!=4&&d[1]!=0x28&&d[1]!=0x48)return s;
    d[3]=read(0x0200480cu,2);d[4]=read(0x0200480eu,2);
    if(d[3]<0||d[4]<=0||d[4]>9999||d[3]>d[4])d[3]=d[4]=-1;
    d[5]=read(0x0200df20u,1);d[6]=read(0x0200df24u,1);d[7]=read(0x0200df29u,1);
    int chat=read(0x02001b90u,1),flags=read(0x02009f38u,1);
    d[11]=(chat<0||flags<0)?-1:((chat!=0||(flags&0x80))?1:0);
    d[12]=read(0x02001b84u,1);d[13]=read(0x02001b85u,1); // map group and number
    if(d[1]==4&&(d[2]==8||d[2]==12)){
        int gauge=read(0x020352a0u,2); if(gauge>=0&&gauge<=0x4000)d[14]=gauge;
        if(d[0]==2){d[15]=read(0x020364c7u,1);d[16]=read(0x020364c8u,1);d[17]=read(0x020364c1u,1);}
    }
    return s;
}
}
