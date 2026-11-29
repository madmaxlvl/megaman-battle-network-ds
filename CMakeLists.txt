cmake_minimum_required(VERSION 3.22.1)
project(petbridge LANGUAGES CXX)
add_library(petbridge SHARED bridge.cpp)
target_link_libraries(petbridge dl log)
