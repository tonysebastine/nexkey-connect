cmake_minimum_required(VERSION 3.22)

project(win-nexkey)
set(CMAKE_CXX_STANDARD 23)

add_compile_definitions(_WIN32 WIN32 SAMPLEV2CREDENTIALPROVIDER_EXPORTS _WINDOWS WINDOWS _USRDLL UNICODE _UNICODE)
add_library(win-nexkey SHARED
        src/win-pcbiounlock.def
        src/resource.rc
        src/common.h
        src/guid.h
        src/guid.cpp
        src/Dll.h
        src/Dll.cpp
        src/helpers.h
        src/helpers.cpp
        src/CSampleProvider.h
        src/CSampleProvider.cpp
        src/CUnlockCredential.h
        src/CUnlockCredential.cpp
        src/CUnlockListener.h
        src/CUnlockListener.cpp
)
target_include_directories(win-nexkey PUBLIC common-cpp/src)
target_link_libraries(win-nexkey PUBLIC Credui Netapi32 Shlwapi Secur32 Wtsapi32 nexkey_common)
add_custom_command(TARGET win-nexkey
        POST_BUILD
        COMMAND ${CMAKE_COMMAND} -E make_directory ${CMAKE_SOURCE_DIR}/desktop/res/natives/${TARGET_OS}/${TARGET_ARCH}
        COMMAND ${CMAKE_COMMAND} -E copy $<TARGET_FILE:win-nexkey> ${CMAKE_SOURCE_DIR}/desktop/res/natives/${TARGET_OS}/${TARGET_ARCH})
