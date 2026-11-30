#include "pet_state.h"
#include <cassert>
#include <map>
#include <cstdio>
int main(){
 std::map<uint32_t,int> ram;
 auto read=[&](uint32_t a,unsigned){auto i=ram.find(a);return i==ram.end()?-1:i->second;};
 auto state=pet::readBn6(read).data;assert(state[0]==0&&state[1]==-1&&state[3]==-1);
 ram[0x020093b0]=0x03000010;ram[0x03000010]=4;ram[0x02001b80]=4;
 ram[0x020047f9]=1;ram[0x020093f8]=0x02002178;ram[0x020021b4]=42|(3<<9);ram[0x020021b6]=0xffff;ram[0x020021b8]=42|(27<<9);
 ram[0x0200480c]=80;ram[0x0200480e]=100;ram[0x02001b84]=2;ram[0x02001b85]=3;
 ram[0x02001c88+0x1e20/8]=0x40;state=pet::readBn6(read).data;assert(state[79]==0x40&&state[80]==-1);assert(state[0]==0&&state[3]==80&&state[4]==100&&state[12]==2&&state[13]==3&&state[14]==-1);
 assert(state[18]==1&&state[19]==(42|(3<<9))&&state[20]==-1&&state[21]==-1&&state[49]==-1);
 ram[0x02001b80]=0x18;ram[0x0200df25]=1;ram[0x0200df20]=4;ram[0x0200df24]=6;ram[0x0200df29]=0;
 state=pet::readBn6(read).data;assert(state[0]==1&&state[6]==6);
 ram[0x02001b80]=12;ram[0x02034881]=8;ram[0x02035292]=120;ram[0x020352a0]=8192;ram[0x020364c7]=2;ram[0x020364c8]=1;ram[0x020364c1]=4;ram[0x020364c6]=5;ram[0x02036508]=2;
 ram[0x0203cdb0]=17|(26<<9);ram[0x0203cdb2]=0xffff;
 state=pet::readBn6(read).data;assert(state[49]==(17|(26<<9))&&state[50]==-1);assert(state[143]==5&&state[144]==2&&state[145]==-1);assert(state[0]==2&&state[14]==8192&&state[15]==2&&state[16]==1&&state[17]==4);
 ram[0x02035292]=0;state=pet::readBn6(read).data;assert(state[0]==0&&state[15]==-1&&state[49]==-1);
 ram[0x0200480c]=101;state=pet::readBn6(read).data;assert(state[3]==-1&&state[4]==-1);
 ram[0x020093f8]=0x02002179;state=pet::readBn6(read).data;assert(state[18]==-1&&state[19]==-1);
 ram[0x03000010]=0;state=pet::readBn6(read).data;assert(state[0]==0&&state[3]==-1&&state[14]==-1);
 std::puts("PET reader fixture tests passed (not gameplay validation)");
}
