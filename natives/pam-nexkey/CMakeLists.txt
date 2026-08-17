cmake_minimum_required(VERSION 3.22)

project(pam_nexkey)
set(CMAKE_CXX_STANDARD 23)
set(CMAKE_SHARED_LIBRARY_PREFIX "")
set(CMAKE_POSITION_INDEPENDENT_CODE ON)

if(WIN32)
    add_compile_definitions(WINDOWS)
elseif(UNIX)
    add_compile_definitions(LINUX)
endif()

add_library(pam_nexkey SHARED
        src/pam_auth.cpp
        src/pam_account.cpp
        src/pam_password.cpp
        src/pam_session.cpp
)
target_include_directories(pam_nexkey PRIVATE common-cpp/src)
target_link_libraries(pam_nexkey PRIVATE pam nexkey_common)
add_custom_command(TARGET pam_nexkey
        POST_BUILD
        COMMAND ${CMAKE_COMMAND} -E make_directory ${CMAKE_SOURCE_DIR}/desktop/res/natives/${TARGET_OS}/${TARGET_ARCH}
        COMMAND ${CMAKE_COMMAND} -E copy $<TARGET_FILE:pam_nexkey> ${CMAKE_SOURCE_DIR}/desktop/res/natives/${TARGET_OS}/${TARGET_ARCH})
