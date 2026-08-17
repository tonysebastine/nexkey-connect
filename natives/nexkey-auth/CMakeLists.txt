cmake_minimum_required(VERSION 3.22)

project(nexkey_auth)
set(CMAKE_CXX_STANDARD 23)

if(WIN32)
    add_compile_definitions(WINDOWS)
elseif(UNIX)
    add_compile_definitions(LINUX)
endif()

add_executable(nexkey_auth
        src/main.cpp
)
target_include_directories(nexkey_auth PRIVATE common-cpp/src)
target_link_libraries(nexkey_auth PRIVATE nexkey_common)
add_custom_command(TARGET nexkey_auth
        POST_BUILD
        COMMAND ${CMAKE_COMMAND} -E make_directory ${CMAKE_SOURCE_DIR}/desktop/res/natives/${TARGET_OS}/${TARGET_ARCH}
        COMMAND ${CMAKE_COMMAND} -E copy $<TARGET_FILE:nexkey_auth> ${CMAKE_SOURCE_DIR}/desktop/res/natives/${TARGET_OS}/${TARGET_ARCH})
