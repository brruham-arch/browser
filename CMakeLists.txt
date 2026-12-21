cmake_minimum_required(VERSION 3.18)
project(browser CXX)
add_library(browser SHARED brw.cpp)
target_link_libraries(browser log dl)
