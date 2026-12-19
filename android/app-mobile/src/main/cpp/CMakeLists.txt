cmake_minimum_required(VERSION 3.22.1)
project(scorika_pitchbend C)

add_library(scorika_pitchbend SHARED pitchbend_jni.c)

find_library(log-lib log)
target_link_libraries(scorika_pitchbend ${log-lib} dl)
