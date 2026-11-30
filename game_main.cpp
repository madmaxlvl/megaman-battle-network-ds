// Private desktop native host. Not bundled in the Android app or CI artifacts.
#include "runtime.h"
int main(int argc,char** argv){
    gbarecomp::RunOptions options{};
    options.builtin_game_name=BN_GAME_NAME;
    options.builtin_rom_sha1=BN_GAME_SHA1;
    options.touch_pad_default=0;
    return gbarecomp::run_game(argc,argv,options);
}
