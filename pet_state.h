#pragma once
#include <array>
#include <cstdint>
// Exact BN6 USA revisions only. A runtime supplies a bounded read callback;
// no writes, guessed offsets for other versions, or emulator-specific types.
namespace pet {
struct State {
    // Existing Android indices 0..11 stay stable. New fields are appended.
    // 18: active folder; 19..48: packed folder entries; 49..78: dealt deck.
    std::array<int,150> data{};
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
    // Folder slot and contents are read-only. BN6 packs chip ID in bits 0..8
    // and code in bits 9..15. Reject unsupported IDs/codes and sentinels.
    auto chip=[&](uint32_t a){int v=read(a,2);return v>=0&&v<=0xffff&&(v&511)>0&&(v&511)<411&&(v>>9)<=26?v:-1;};
    int slot=read(0x020047f9u,1);
    int folderPtr=read(0x020093f8u,4);
    if(slot>=0&&slot<3&&folderPtr==0x02002178){
        d[18]=slot;
        for(unsigned i=0;i<30;i++)d[19+i]=chip(static_cast<uint32_t>(folderPtr)+slot*60u+i*2u);
    }
    // Library/PA flags: 0x1e20 + id, MSB-first, read only.
    if(d[3]>=0&&d[4]>0)for(unsigned i=0;i<64;i++)d[79+i]=read(0x02001c88u+0x1e20u/8u+i,1);
    if(d[1]==4&&(d[2]==8||d[2]==12)){
        int gauge=read(0x020352a0u,2); if(gauge>=0&&gauge<=0x4000)d[14]=gauge;
        if(d[0]==2){for(unsigned i=0;i<30;i++)d[49+i]=chip(0x0203cdb0u+i*2u);d[15]=read(0x020364c7u,1);d[16]=read(0x020364c8u,1);d[17]=read(0x020364c1u,1);int hand=read(0x020364c6u,1);if(hand>=1&&hand<=10)d[143]=hand;int count=d[16];if(count>=0&&count<=6&&d[143]>0){for(int i=0;i<count;i++){int v=read(0x02036508u+i,1);if(v>=0&&v<d[143])d[144+i]=v;}}}
    }
    return s;
}
}
