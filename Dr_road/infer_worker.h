// inference_thread.h
#pragma once
#include <QThread>
#include <QString>
#include "py_evaluator.h"

class InferenceThread : public QThread {
    Q_OBJECT
public:
    explicit InferenceThread(PyEvaluator* evaluator, QObject* parent=nullptr)
        : QThread(parent), evaluator_(evaluator) {}

signals:
    void inferenceDone(const QString& resultPath);

public slots:
    void runInference(const QString& inputPath);

private:
    PyEvaluator* evaluator_;
};

// inference_thread.cpp
#include "inference_thread.h"
#include <QDir>
#include <QFileInfo>
#include <QDateTime>
#include <QImage>
#include <QDebug>

void InferenceThread::runInference(const QString& inputPath) {
    QString savedPath;
    QString err;
    const QString outDir = "/home/ssafy/result/image/output";
    QDir().mkpath(outDir);

    bool ok = evaluator_->inferOne(inputPath, outDir, &savedPath, &err);
    if (!ok || savedPath.isEmpty()) {
        qDebug() << "[Eval] failed or no detection:" << err;
        return;
    }

    // ÃÖÁ¾ ÆÄÀÏ¸í Á¤¸®
    const QString ts = QDateTime::currentDateTimeUtc().toString("yyyyMMdd_HHmmss_zzz");
    const QString finalPath = outDir + "/detect_" + ts + ".jpg";
    if (!QFile::rename(savedPath, finalPath)) {
        QFile::remove(finalPath);
        QFile::copy(savedPath, finalPath);
    }

    emit inferenceDone(finalPath);
}
