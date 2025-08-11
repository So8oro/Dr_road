#include "camera_handler.h"
#include <QDir>
#include <QDateTime>
#include <QElapsedTimer>
#include <QDebug>
#include <opencv2/opencv.hpp>

void CameraThread::run() {
    // ÀÔ·Â/Ãâ·Â Æú´õ´Â ¿ªÇÒ¸¸ ºÐ¸® (Ãß·ÐÀº MainWindow¿¡¼­ outputdir »ç¿ë)
    const QString inputDir = "/home/ssafy/result/image/input";      // Ãß·Ð¿ë ÀÔ·Â Æú´õ
    QDir().mkpath(inputDir);

    // µð½ºÇÃ·¹ÀÌ¿ë: UI¿¡¼­ ¹Ù·Î º¸¿©ÁÙ ÇÁ·¹ÀÓ
    if (!cap.open(0, cv::CAP_V4L2)) {
        qDebug() << "[ERROR] Ä«¸Þ¶ó ¿­±â ½ÇÆÐ";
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

        // UI¿¡ ½Ç½Ã°£ Ç¥½Ã
        static bool printedResolution = false;
        if (!printedResolution) {
            qDebug() << "[INFO] First frame:" << frame.cols << "x" << frame.rows;
            printedResolution = true;
        }
        emit frameReady(convertToQImage(frame));

        // 2ÃÊ¸¶´Ù ÇÑ Àå¾¿ ÀÔ·Â Æú´õ¿¡ ÀúÀå (MainWindowÀÇ inferDir°¡ ÁÖ±âÀûÀ¸·Î Ã³¸®)
        if (saveThrottle.elapsed() > 2000) {
            saveThrottle.restart();

            const QString ts = QDateTime::currentDateTime().toString("yyyyMMdd_HHmmss_zzz");
            const QString fname = QString("frame_%1.jpg").arg(ts);
            const QString fpath = inputDir + "/" + fname;

            // JPEG·Î ÀúÀå(Ç°Áú ±âº»). ÇÊ¿äÇÏ¸é imwrite ÆÄ¶ó¹ÌÅÍ Á¶Á¤
            if (!cv::imwrite(fpath.toStdString(), frame)) {
                qDebug() << "[WARN] ÇÁ·¹ÀÓ ÀúÀå ½ÇÆÐ:" << fpath;
            } else {
                // ÇÊ¿äÇÏ¸é ÀúÀå ÀÌº¥Æ® ½ÅÈ£¸¦ ¸¸µé ¼öµµ ÀÖÀ½ (Áö±ÝÀº UI¿¡¼­ ¾È ¾¸)
                // qDebug() << "[SAVE]" << fpath;
            }
        }

        QThread::msleep(16); // ~60 FPS Ä¸Ã³ ·çÇÁ
    }
}

cv::Mat CameraThread::getCameraFrame() {
    cv::Mat frame;
    cap >> frame;
    return frame;
}

QImage CameraThread::convertToQImage(const cv::Mat& mat) {
    // BGR 3Ã¤³Î °¡Á¤
    return QImage(mat.data, mat.cols, mat.rows, mat.step, QImage::Format_RGB888).rgbSwapped();
}

CameraThread::CameraThread(QObject *parent)
    : QThread(parent)
{
    // Ä«¸Þ¶ó ÃÊ±âÈ­´Â run()¿¡¼­ ¼öÇà
}
