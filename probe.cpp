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
    // Model a real generated caller: BX LR must unwind to the host,
    // rather than dispatching the uncompiled sentinel as guest code.
    const uint32_t return_pc = g_cpu.R[14];
    const uint32_t initial_depth = runtime_call_stack_depth();
    if (!runtime_has_static_entry(g_cpu.R[15], 0)) {
        std::fputs("Missing static ARM entry\n", stderr); return 1;
    }
    if (runtime_has_static_entry(return_pc, 0)) {
        std::fputs("Return sentinel unexpectedly compiled\n", stderr); return 1;
    }
    runtime_call_push_return(return_pc);
    runtime_dispatch(g_cpu.R[15]);
    const uint32_t final_depth = runtime_call_stack_depth();
    std::printf("Host return frame: before=%u after=%u\n", initial_depth, final_depth);
    if (final_depth != initial_depth) {
        std::fputs("Generated return did not consume host frame\n", stderr); return 1;
    }
    const auto actual=bus.read32(0x02000000u);
    std::printf("Generated ARM execution: R0=%u RAM=%u PC=%08x\n",g_cpu.R[0],actual,g_cpu.R[15]);
    if(g_cpu.R[0]!=42||actual!=42||g_cpu.R[15]!=0x080000e0u) return 1;
    std::puts("PASS: generated native instructions executed and updated GBA bus memory");
    return 0;
}
