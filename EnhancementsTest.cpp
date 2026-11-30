#include "enhancements.h"
#include <cassert>
#include <cstdio>
int main(){pet::State a,b;a.data.fill(-1);b.data.fill(-1);for(auto* s:{&a,&b}){s->data[0]=0;s->data[1]=4;s->data[2]=12;s->data[8]=12;}a.data[14]=100;b.data[14]=120;
 assert(pet::fasterGauge(a,b,2)==140);assert(pet::fasterGauge(a,b,4)==180);assert(pet::fasterGauge(a,b,1)==-1);b.data[14]=100;assert(pet::fasterGauge(a,b,4)==-1);b.data[14]=80;assert(pet::fasterGauge(a,b,4)==-1);b.data[14]=500;assert(pet::fasterGauge(a,b,4)==-1);a.data[14]=16360;b.data[14]=16380;assert(pet::fasterGauge(a,b,4)==16384);b.data[8]=8;assert(pet::fasterGauge(a,b,4)==-1);b.data[8]=12;b.data[2]=4;assert(pet::fasterGauge(a,b,4)==-1);std::puts("Custom Gauge safety fixtures passed");}
