// Internal generated-code execution test. Original synthetic cartridge only.
#include <cstdint>
#include <cstdio>
#include <fstream>
#include <vector>
#include <iterator>
#include "gba_bus.h"
#include "gba_ppu.h"
#include "runtime.h"
#include "runtime_arm.h"
#include "runtime_bus_bridge.h"
#include "sha1.h"
int main(int argc, char** argv) {
    if (argc != 2) return 2;
    std::ifstream in(argv[1], std::ios::binary);
    std::vector<uint8_t> rom((std::istreambuf_iterator<char>(in)), {});
    if (rom.size() != 256 || gba::sha1(rom.data(),rom.size()).hex() != BN_TEST_SHA1) {
        std::fputs("Synthetic cartridge identity mismatch\n",stderr); return 2;
    }
    gba::GbaBus bus;
    gba::GbaPpu ppu;
    bus.set_rom(rom.data(),rom.size());
    bus.io().set_ppu(&ppu); bus.io().set_bus(&bus);
    gbarecomp::set_active_bus(&bus); gbarecomp::set_active_ppu(&ppu);
    runtime_init(&bus);
    for (int i=0;i<16;++i) g_cpu.R[i]=0;
    g_cpu.R[15]=0x080000c0u;
    g_cpu.R[13]=0x03007f00u;
    g_cpu.R[14]=0x080000e0u;
    g_cpu.banked_sp[ARM_BANK_USER]=0x03007f00u;
    g_cpu.banked_sp[ARM_BANK_IRQ]=0x03007fa0u;
    g_cpu.banked_sp[ARM_BANK_SUPERVISOR]=0x03007fe0u;
    g_cpu.cpsr=CPSR_I_BIT|CPSR_F_BIT|0x1fu;
    runtime_dispatch(g_cpu.R[15]);
    const auto actual=bus.read32(0x02000000u);
    std::printf("Generated ARM execution: R0=%u RAM=%u PC=%08x\n",g_cpu.R[0],actual,g_cpu.R[15]);
    if(g_cpu.R[0]!=42||actual!=42||g_cpu.R[15]!=0x080000e0u) return 1;
    std::puts("PASS: generated native instructions executed and updated GBA bus memory");
    return 0;
}
