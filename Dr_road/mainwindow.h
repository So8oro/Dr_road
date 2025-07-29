#ifndef MAINWINDOW_H
#define MAINWINDOW_H

#include <QMainWindow>
#include <QTimer>
#include <QImage>
#include <QPixmap>
#include <opencv2/opencv.hpp>
#include <QDate>
#include <QTime>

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

    double cur_lat;
    double cur_lon;
    int cur_azi;
};

#endif // MAINWINDOW_H
