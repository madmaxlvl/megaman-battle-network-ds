#pragma once
#include "pet_state.h"
#include <algorithm>
namespace pet {
// Only called by the exact-revision BN6 adapter. Increase the game's own
// measured positive charge delta; never advance a paused or reset gauge.
inline int fasterGauge(const State& before,const State& after,int multiplier){
 const auto& a=before.data; const auto& b=after.data;
 if(multiplier<2||multiplier>4||a[1]!=4||b[1]!=4||a[2]!=12||b[2]!=12||a[8]!=12||b[8]!=12||a[0]!=0||b[0]!=0)return -1;
 if(a[14]<0||b[14]<=a[14]||b[14]>=0x4000)return -1;
 int delta=b[14]-a[14];
 // A large jump may be a game event rather than normal charging.
 if(delta>256)return -1;
 return std::min(0x4000,b[14]+delta*(multiplier-1));
}
}
