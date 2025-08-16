#include "camera_handler.h"
#include <QDir>
#include <QDateTime>
#include <QElapsedTimer>
#include <QDebug>
#include <opencv2/opencv.hpp>

void CameraThread::run() {
    // AO¡¤A/Aa¡¤A ¨¡u¢¥o¢¥A ¢¯¨£CO¢¬¢¬ ¨¬¨¢¢¬¢ç (A©¬¡¤¨¢A¨¬ MainWindow¢¯¢®¨ù¡© outputdir ¡íc¢¯e)
    const QString inputDir = "/home/ssafy/result/image/input";      // A©¬¡¤¨¢¢¯e AO¡¤A ¨¡u¢¥o
    QDir().mkpath(inputDir);

    // ¥ì©£¨ö¨¬CA¡¤©öAI¢¯e: UI¢¯¢®¨ù¡© ©öU¡¤I ¨¬¢¬¢¯¨ÏAU CA¡¤©öAO
    if (!cap.open(0, cv::CAP_V4L2)) {
        qDebug() << "[ERROR] A¡ì¢¬¨­¢Òo ¢¯¡©¡¾a ¨öC¨¡¨¢";
        return;
    }
    cap.set(cv::CAP_PROP_FRAME_WIDTH, 720);
    cap.set(cv::CAP_PROP_FRAME_HEIGHT, 480);

    const double actualWidth  = cap.get(cv::CAP_PROP_FRAME_WIDTH);
    const double actualHeight = cap.get(cv::CAP_PROP_FRAME_HEIGHT);
    qDebug() << "[INFO] Camera:" << actualWidth << "x" << actualHeight;

    QElapsedTimer saveThrottle;
    saveThrottle.start();

    while (true) {
        cv::Mat frame = getCameraFrame();
        if (frame.empty()) {
            QThread::msleep(10);
            continue;
        }

        // UI¢¯¢® ¨öC¨öA¡Æ¡Ì C¡Í¨öA
        static bool printedResolution = false;
        if (!printedResolution) {
            qDebug() << "[INFO] First frame:" << frame.cols << "x" << frame.rows;
            printedResolution = true;
        }
        emit frameReady(convertToQImage(frame));

        // 2AE¢¬¢Ò¢¥U CN Aa¨ú¢¯ AO¡¤A ¨¡u¢¥o¢¯¢® AuAa (MainWindowAC inferDir¡Æ¢® AO¡¾aAuA¢¬¡¤I A©ø¢¬¢ç)
        if (saveThrottle.elapsed() > 1000) { // 1AE
            saveThrottle.restart();

            const QString fname = QString("frame.jpg");
            const QString fpath = inputDir + "/" + fname;

            if (cv::imwrite(fpath.toStdString(), frame)) {
                emit imageSaved(fpath);  // ¢®c AuAa A¡ÀEA ¨öA¡¾¡¿©øI ©ö©¬Ca
            } else {
                qDebug() << "[WARN] CA¡¤©öAO AuAa ¨öC¨¡¨¢:" << fpath;
            }
        }

        QThread::msleep(16); // ~60 FPS A¢¬A©ø ¡¤cCA
    }
}

cv::Mat CameraThread::getCameraFrame() {
    cv::Mat frame;
    cap >> frame;
    return frame;
}

QImage CameraThread::convertToQImage(const cv::Mat& mat) {
    // BGR 3A¢´©øI ¡Æ¢®A¢´
    return QImage(mat.data, mat.cols, mat.rows, mat.step, QImage::Format_RGB888).rgbSwapped();
}

CameraThread::CameraThread(QObject *parent)
    : QThread(parent)
{
    // A¡ì¢¬¨­¢Òo AE¡¾aE¡©¢¥A run()¢¯¢®¨ù¡© ¨ùoCa
}
