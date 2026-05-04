cmake_minimum_required(VERSION 3.22.1)

project("kernel")

set(CMAKE_CXX_STANDARD 23)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

find_library(log-lib log)
find_library(z-lib z)
find_library(android-lib android)

file(GLOB_RECURSE CPP_FILES
    "${CMAKE_CURRENT_SOURCE_DIR}/lib/*.cpp"
    "${CMAKE_CURRENT_SOURCE_DIR}/tool/*.cpp"
    "${CMAKE_CURRENT_SOURCE_DIR}/common/*.cpp"
)

file(GLOB_RECURSE C_FILES
    "${CMAKE_CURRENT_SOURCE_DIR}/lib/*.c"
    "${CMAKE_CURRENT_SOURCE_DIR}/lib/libpng/pngarm.c"
    "${CMAKE_CURRENT_SOURCE_DIR}/tool/*.c"
    "${CMAKE_CURRENT_SOURCE_DIR}/common/*.c"
)

add_library(
    kernel
    SHARED
    ${CPP_FILES}
    ${C_FILES}
)

function(add_subdirectories_recursive result curdir)
    file(GLOB children RELATIVE ${curdir} ${curdir}/*)
    set(dirlist "")
    foreach(child ${children})
        if(IS_DIRECTORY ${curdir}/${child})
            if(NOT ${child} STREQUAL "msinttypes")
                list(APPEND dirlist ${curdir}/${child})
                add_subdirectories_recursive(subdirs ${curdir}/${child})
                list(APPEND dirlist ${subdirs})
            endif()
        endif()
    endforeach()
    set(${result} ${dirlist} PARENT_SCOPE)
endfunction()

set(INCLUDE_DIRS "")
foreach(base_dir lib tool common)
    set(full_path ${CMAKE_CURRENT_SOURCE_DIR}/${base_dir})
    list(APPEND INCLUDE_DIRS ${full_path})
    add_subdirectories_recursive(subdirs ${full_path})
    list(APPEND INCLUDE_DIRS ${subdirs})
endforeach()

target_include_directories(kernel PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}
    ${INCLUDE_DIRS}
)

set_source_files_properties(${CPP_FILES} PROPERTIES COMPILE_FLAGS
    "-std=c++23 -frtti -fexceptions -O3 -DNDEBUG -Wno-c++11-narrowing -DUSE_STD_FILESYSTEM"
)

set_source_files_properties(${C_FILES} PROPERTIES COMPILE_FLAGS
    "-O3 -DNDEBUG -fPIC"
)

target_link_libraries(
    kernel
    ${log-lib}
    ${z-lib}
    ${android-lib}
)