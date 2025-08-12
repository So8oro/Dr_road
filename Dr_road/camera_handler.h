// camera_thread.h
#ifndef CAMERATHREAD_H
#define CAMERATHREAD_H

#include <QThread>
#include <QImage>
#include <QElapsedTimer>
#include <QDateTime>
#include <QDir>
#include <QDebug>
#include <opencv2/opencv.hpp>


class CameraThread : public QThread {
    Q_OBJECT
     \

public:
    void run() override;
    explicit CameraThread(QObject *parent = nullptr);

signals:
    void frameReady(QImage);
    void imageSaved(const QString& filePath);


private:
    cv::VideoCapture cap;
    cv::Mat getCameraFrame();
    QImage convertToQImage(const cv::Mat& mat);
};

#endif // CAMERATHREAD_H
