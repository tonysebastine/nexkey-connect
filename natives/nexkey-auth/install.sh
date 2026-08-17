#!/bin/bash
cd cmake-build-debug || exit
cmake ..
cd ..
cmake --build ./cmake-build-debug --target all
su -c "cp cmake-build-debug/nexkey_auth /usr/sbin/nexkey_auth && chmod +x /usr/sbin/nexkey_auth && chmod u+s /usr/sbin/nexkey_auth"
