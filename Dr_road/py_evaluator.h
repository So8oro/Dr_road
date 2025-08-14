// PyEvaluator.h
#pragma once
#include <QString>
struct _object; typedef _object PyObject;

class PyEvaluator {
public:
    PyEvaluator(const QString& pyModuleDir,
                const QString& weight,
                double score_thresh);
    ~PyEvaluator();

    bool inferDir(const QString& inputDir,
                  const QString& outputDir,
                  QString* errMsg = nullptr);

    // ? ¢¥UAI AI©öIAo
    bool inferOne(const QString& imagePath,
                  const QString& outputDir,
                  QString* outSavedPath = nullptr,
                  QString* errMsg = nullptr);

private:
    bool ok_ = false;
    PyObject* pSession_ = nullptr;
};
