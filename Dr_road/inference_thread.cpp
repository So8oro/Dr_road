// inference_thread.cpp
#include "inference_thread.h"
#include <QDir>
#include <QFileInfo>
#include <QFile>
#include <QDateTime>
#include <QImage>
#include <QDebug>

void InferenceThread::run() {
    // QThread »ó¼Ó + ½½·Ô »ç¿ë ½Ã, ÀÌº¥Æ® ·çÇÁ°¡ ÀÖ¾î¾ß
    // QueuedConnectionÀ¸·Î ³Ñ¾î¿Â runInference°¡ ÀÌ ½º·¹µå¿¡¼­ ½ÇÇàµË´Ï´Ù.
    exec();
}

void InferenceThread::runInference(const QString& inputPath) {
    if (!evaluator_) {
        qDebug() << "[Eval] evaluator_ is null";
        return;
    }
    QFileInfo fi(inputPath);
    if (!fi.exists()) {
        qDebug() << "[Eval] input not found:" << inputPath;
        return;
    }

    const QString outDir = "/home/ssafy/result/image/output";
    QDir().mkpath(outDir);

    QString savedPath;   // PyEvaluator°¡ ÀÓ½Ã °á°ú ÆÄÀÏ °æ·Î¸¦ ¿©±â¿¡ Ã¤¿öÁÜ
    QString err;
    const bool ok = evaluator_->inferOne(inputPath, outDir, &savedPath, &err);

    if (!ok) {
        qDebug() << "[Eval] failed:" << err;
        return;
    }
    if (savedPath.isEmpty()) {
        qDebug() << "[Eval] no detection";
        return;
    }
    if (!QFileInfo::exists(savedPath)) {
        qDebug() << "[Eval] saved image not found:" << savedPath;
        return;
    }

    // ÃÖÁ¾ ÀÌ¸§: detect_UTCÅ¸ÀÓ½ºÅÆÇÁ.jpg
    const QString ts = QDateTime::currentDateTimeUtc().toString("yyyyMMdd_HHmmss_zzz");
    const QString finalPath = outDir + "/detect_" + ts + ".jpg";

    bool renamed = QFile::rename(savedPath, finalPath);
    if (!renamed) {
        // rename ½ÇÆÐ ½Ã copy·Î ´ëÃ¼
        QFile::remove(finalPath);
        if (QFile::copy(savedPath, finalPath)) {
            QFile::remove(savedPath);
            renamed = true;
        }
    }

    if (!renamed) {
        qDebug() << "[Eval] rename/copy failed; keep original:" << savedPath;
        emit inferenceDone(savedPath);     // ±×·¡µµ °á°ú °æ·Î Àü´Þ
    } else {
        emit inferenceDone(finalPath);     // ÃÖÁ¾ °æ·Î Àü´Þ
    }
}
