cmake_minimum_required(VERSION 3.22.1)

project("modeb_detector")

add_library(modeb_detector SHARED
    modeb_detector.cpp)

find_library(log-lib log)

target_link_libraries(modeb_detector ${log-lib})
