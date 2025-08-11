#include "python_bridge.h"
#include <Python.h>
#include <mutex>

static std::once_flag gOnce;          // Py_Initialize 1È¸ º¸Àå (PyDetect_Init¿¡¼­µµ »ç¿ë)
static bool gInited = false;
static PyObject* gModule = nullptr;
static PyObject* gFuncPredict = nullptr;

static void logPyError(const char* tag) {
    if (PyErr_Occurred()) PyErr_Print();
}

// --- Ãß°¡: ºÎÆ®½ºÆ®·¦/¼Ë´Ù¿î ---
bool PyBootstrapOnce() {
    std::call_once(gOnce, [](){
        Py_Initialize();
    });
    return Py_IsInitialized();
}

void PyShutdownOnce() {
    // ¸ðµ¨ Á¤¸® + ÀÎÅÍÇÁ¸®ÅÍ Á¾·á
    PyDetect_Finalize();  // ³»ºÎ¿¡¼­ Py_Finalize()±îÁö È£ÃâÇÏµµ·Ï ±¸ÇöµÇ¾î ÀÖÀ½
}

// ±âÁ¸ PyDetect_Init / PyDetect_PredictPath / PyDetect_Finalize ±¸ÇöÀº ±×´ë·Î À¯Áö
bool PyDetect_Init(const QString& moduleDir, const QString& moduleName) {
    std::call_once(gOnce, [](){
        Py_Initialize();
    });
    if (!Py_IsInitialized()) return false;

    PyGILState_STATE gil = PyGILState_Ensure();
    bool ok = false;
    do {
        PyObject* sysPath = PySys_GetObject("path"); // borrowed
        if (!sysPath) { logPyError("sys.path"); break; }
        PyObject* pyDir = PyUnicode_FromString(moduleDir.toUtf8().constData());
        if (!pyDir) { logPyError("pyDir"); break; }
        int exists = PySequence_Contains(sysPath, pyDir);
        if (exists == 0) {
            if (PyList_Append(sysPath, pyDir) != 0) { Py_DECREF(pyDir); logPyError("append"); break; }
        }
        Py_DECREF(pyDir);

        PyObject* name = PyUnicode_FromString(moduleName.toUtf8().constData());
        if (!name) { logPyError("name"); break; }
        PyObject* module = PyImport_Import(name);
        Py_DECREF(name);
        if (!module) { logPyError("import"); break; }

        PyObject* func = PyObject_GetAttrString(module, "predict_from_path");
        if (!func || !PyCallable_Check(func)) { Py_XDECREF(func); Py_DECREF(module); logPyError("get func"); break; }

        gModule = module;
        // predict_from_path °¡Á®¿À±â (±âÁ¸ ±×´ë·Î)
        gFuncPredict = PyObject_GetAttrString(module, "predict_from_path");
        gInited = true;
        ok = true;
    } while(false);
    PyGILState_Release(gil);
    return ok;
}
bool PyDetect_CallInit(const QString& weights,
                       const QString& cfgName,
                       bool useCuda,
                       double scoreTh)
{
    if (!gModule) return false;
    PyGILState_STATE gil = PyGILState_Ensure();
    bool ok = false;
    do {
        PyObject* f = PyObject_GetAttrString(gModule, "init");
        if (!f || !PyCallable_Check(f)) { Py_XDECREF(f); break; }

        PyObject* args = Py_BuildValue("(ssOd)",
            weights.toUtf8().constData(),
            cfgName.toUtf8().constData(),
            useCuda ? Py_True : Py_False, // O·Î ¹ÞÀº ÀÚ¸®
            scoreTh
        );
        // À§¿¡¼­ 'O'´Â borrowed°¡ ¾Æ´Ï¶ó ±×´ë·Î Py_True/False¸¦ ³Ö¾îµµ µÊ

        PyObject* ret = PyObject_CallObject(f, args);
        Py_DECREF(args);
        Py_DECREF(f);
        if (!ret) { PyErr_Print(); break; }

        ok = PyObject_IsTrue(ret) == 1 || ret != Py_None;
        Py_DECREF(ret);
    } while(false);
    PyGILState_Release(gil);
    return ok;
}

bool PyDetect_PredictPath(const QString& inPath, const QString& outPath) {
    if (!gInited || !gFuncPredict) return false;
    PyGILState_STATE gil = PyGILState_Ensure();
    bool ok = false;
    do {
        PyObject* args = Py_BuildValue("(ss)", inPath.toUtf8().constData(), outPath.toUtf8().constData());
        if (!args) { logPyError("build args"); break; }
        PyObject* ret = PyObject_CallObject(gFuncPredict, args);
        Py_DECREF(args);
        if (!ret) { logPyError("call"); break; }
        ok = (PyObject_IsTrue(ret) == 1);
        Py_DECREF(ret);
    } while(false);
    PyGILState_Release(gil);
    return ok;
}

void PyDetect_Finalize() {
    PyGILState_STATE gil = PyGILState_Ensure();
    Py_XDECREF(gFuncPredict); gFuncPredict = nullptr;
    Py_XDECREF(gModule);      gModule      = nullptr;
    gInited = false;
    PyGILState_Release(gil);
    if (Py_IsInitialized()) Py_Finalize();
}
