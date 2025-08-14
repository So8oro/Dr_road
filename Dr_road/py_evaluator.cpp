#define PY_SSIZE_T_CLEAN
#ifdef slots
#undef slots
#endif
#include <Python.h>

#include "py_evaluator.h"
#include <QDebug>

static QString dumpPyErr() {
    if (!PyErr_Occurred()) return "no python error";
    PyObject *ptype=nullptr, *pval=nullptr, *ptrace=nullptr;
    PyErr_Fetch(&ptype, &pval, &ptrace);
    PyErr_NormalizeException(&ptype, &pval, &ptrace);
    PyObject* s = PyObject_Str(pval ? pval : Py_None);
    QString msg = s ? QString::fromUtf8(PyUnicode_AsUTF8(s)) : "unknown";
    Py_XDECREF(s); Py_XDECREF(ptype); Py_XDECREF(pval); Py_XDECREF(ptrace);
    return msg;
}

/* ====== ¡íy¨ù¨¬AU (©öY¥ìa¨öA A¢´AC CE¢¯a) ====== */
PyEvaluator::PyEvaluator(const QString& pyModuleDir,
                         const QString& weight,
                         double score_thresh)
{
    // AO¨ùO ¨ö¨¬AO: ¢¬¥ìA¨Ï E¢çAI¢¯e
    if (!Py_IsInitialized()) {
        Py_Initialize();
        PyEval_SaveThread();
    }

    PyGILState_STATE g = PyGILState_Ensure();

    // sys.path A©¬¡Æ¢®
    PyObject* sysPath = PySys_GetObject(const_cast<char*>("path"));
    PyObject* pPath = PyUnicode_FromString(pyModuleDir.toUtf8().constData());
    PyList_Append(sysPath, pPath);
    Py_DECREF(pPath);

    // evaluator.EvalSession(weight, score) ¡íy¨ù¨¬
    PyObject* pName = PyUnicode_FromString("evaluator");
    PyObject* pModule = PyImport_Import(pName);
    if (!pModule) {
        qDebug() << "[Py] import evaluator failed:" << dumpPyErr();
        PyGILState_Release(g);
        return;
    }
    Py_DECREF(pName);
    if (!pModule) { qDebug() << "[Py] import evaluator failed:" << dumpPyErr(); PyGILState_Release(g); return; }

    PyObject* pClass = PyObject_GetAttrString(pModule, "EvalSession");
    Py_DECREF(pModule);
    if (!pClass || !PyCallable_Check(pClass)) { qDebug() << "[Py] EvalSession not found:" << dumpPyErr(); Py_XDECREF(pClass); PyGILState_Release(g); return; }

    PyObject* pArgs = PyTuple_New(2);
    PyTuple_SetItem(pArgs, 0, PyUnicode_FromString(weight.toUtf8().constData()));
    PyTuple_SetItem(pArgs, 1, PyFloat_FromDouble(score_thresh));

    pSession_ = PyObject_CallObject(pClass, pArgs);
    Py_DECREF(pClass);
    Py_DECREF(pArgs);

    if (!pSession_) { qDebug() << "[Py] EvalSession ctor failed:" << dumpPyErr(); PyGILState_Release(g); return; }

    ok_ = true;
    PyGILState_Release(g);
}

/* ====== ¨ùO¢¬eAU (©öY¥ìa¨öA A¢´AC CE¢¯a) ====== */
PyEvaluator::~PyEvaluator() {
    PyGILState_STATE g = PyGILState_Ensure();
    if (pSession_) { Py_DECREF(pSession_); pSession_ = nullptr; }
    PyGILState_Release(g);
}

/* ====== inferDir (©öY¥ìa¨öA A¢´AC CE¢¯a) ====== */
bool PyEvaluator::inferDir(const QString& inputDir,
                           const QString& outputDir,
                           QString* errMsg) {
    if (!ok_ || !pSession_) { if (errMsg) *errMsg = "Python session not initialized"; return false; }

    PyGILState_STATE g = PyGILState_Ensure();

    PyObject* pFunc = PyObject_GetAttrString(pSession_, "infer_dir");
    if (!pFunc || !PyCallable_Check(pFunc)) {
        if (errMsg) *errMsg = "infer_dir not callable: " + dumpPyErr();
        Py_XDECREF(pFunc);
        PyGILState_Release(g);
        return false;
    }

    PyObject* pArgs = PyTuple_New(2);
    PyTuple_SetItem(pArgs, 0, PyUnicode_FromString(inputDir.toUtf8().constData()));
    PyTuple_SetItem(pArgs, 1, PyUnicode_FromString(outputDir.toUtf8().constData()));

    PyObject* pRes = PyObject_CallObject(pFunc, pArgs);
    Py_DECREF(pFunc);
    Py_DECREF(pArgs);

    if (!pRes) { if (errMsg) *errMsg = "Python call failed: " + dumpPyErr(); PyGILState_Release(g); return false; }

    Py_DECREF(pRes);
    PyGILState_Release(g);
    return true;
}

/* ====== inferOne (AI©öI AOA¢¬¢¥I A?Ao) ====== */
bool PyEvaluator::inferOne(const QString& imagePath,
                           const QString& outputDir,
                           QString* outSavedPath,
                           QString* errMsg) {
    if (!ok_ || !pSession_) {
        if (errMsg) *errMsg = "Python session not initialized";
        return false;
    }

    PyGILState_STATE g = PyGILState_Ensure();

    PyObject* pFunc = PyObject_GetAttrString(pSession_, "infer_one");
    if (!pFunc || !PyCallable_Check(pFunc)) {
        if (errMsg) *errMsg = "infer_one not callable: " + dumpPyErr();
        Py_XDECREF(pFunc);
        PyGILState_Release(g);
        return false;
    }

    PyObject* pArgs = PyTuple_New(2);
    PyTuple_SetItem(pArgs, 0, PyUnicode_FromString(imagePath.toUtf8().constData()));
    PyTuple_SetItem(pArgs, 1, PyUnicode_FromString(outputDir.toUtf8().constData()));

    PyObject* pRes = PyObject_CallObject(pFunc, pArgs);
    Py_DECREF(pFunc);
    Py_DECREF(pArgs);

    if (!pRes) {
        if (errMsg) *errMsg = "Python call failed: " + dumpPyErr();
        PyGILState_Release(g);
        return false;
    }

    if (outSavedPath && PyUnicode_Check(pRes)) {
        *outSavedPath = QString::fromUtf8(PyUnicode_AsUTF8(pRes));
    }
    Py_DECREF(pRes);
    PyGILState_Release(g);
    return true;
}
