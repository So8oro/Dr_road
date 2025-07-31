#ifndef MAINWINDOW_H
#define MAINWINDOW_H

#include <QMainWindow>
#include <QTimer>
#include <QImage>
#include <QPixmap>
#include <opencv2/opencv.hpp>
#include <QDate>
#include <QTime>
#include "magnetometer_handler.h"
#include "gps_handler.h"
#include "camera_handler.h"

QT_BEGIN_NAMESPACE
namespace Ui { class MainWindow; }
QT_END_NAMESPACE

class MainWindow : public QMainWindow {
    Q_OBJECT

public:
    MainWindow(QWidget *parent = nullptr);
    ~MainWindow();

private slots:
    //void updateFrame();  // Ä«¸Þ¶ó ÇÁ·¹ÀÓ ¾÷µ¥ÀÌÆ®¿ë ½½·Ô
    void onDefectDetected(const QImage &img, const QString& imagePath);
    void onFrameReady(const QImage &img);
    void updateDateTime();
    void onMagStatusChanged(bool connect);
    void onGpsStatusChanged(bool connect);
    void showAzimuth(int filtered_heading);
    void showGpsdata(double latitude, double longitude);
    void writeLog(const QString& message);

private:
    Ui::MainWindow *ui;
    QTimer *timer;

    CameraThread *cameraThread;
    GpsThread *gpsHandler;
    MagThread *magHandler;

    bool isFullScreenMode = true;
    void toggleFullscreen();
    double cur_lat;
    double cur_lon;
    int cur_azi;

protected:
    void keyPressEvent(QKeyEvent *event) override;

};

#endif // MAINWINDOW_H
