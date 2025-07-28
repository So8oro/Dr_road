#pragma once

// [Python/C API] Debug ºôµå ½Ã, "Python27_d.lib" ¿¡·¯
// https://kiya.tistory.com/2
// (pyconfig.h, object.h ¼öÁ¤ ÇÊ¿ä)

// https://stackoverflow.com/questions/23068700/embedding-python3-in-qt-5
#   pragma push_macro("slots")
#   undef slots

#       define PY_SSIZE_T_CLEAN
#       include <Python.h>

#   pragma pop_macro("slots")
