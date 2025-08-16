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
#include "py_evaluator.h"
#include <atomic>
QT_BEGIN_NAMESPACE
namespace Ui { class MainWindow; }
QT_END_NAMESPACE

class MainWindow : public QMainWindow {
    Q_OBJECT

public:
    MainWindow(QWidget *parent = nullptr);
    ~MainWindow();

private slots:
    //void updateFrame();  // A¡ì¢¬¨­¢Òo CA¡¤©öAO ¨ú¡À¥ì¡ÍAI¨¡¢ç¢¯e ¨ö¨ö¡¤O
    void onDefectDetected(const QImage &img, const QString& imagePath);
    void onFrameReady(const QImage &img);
    void updateDateTime();
    void onMagStatusChanged(bool connect);
    void onGpsStatusChanged(bool connect);
    void showAzimuth(int filtered_heading);
    void showGpsdata(double latitude, double longitude);
    void writeLog(const QString& message);
    void on_open_btn_clicked();
    void on_search_filter_btn_clicked();
    void loadLogFile(const QString &filePath);
    void set_filter_search(const QString& search1,
                           const QString& search2,
                           const QString& filter1,
                           const QString& filter2,
                           bool isAndSearch
                           );


private:
    Ui::MainWindow *ui;
    QTimer *timer;

    CameraThread *cameraThread;
    GpsThread *gpsHandler;
    MagThread *magHandler;

    PyEvaluator* evaluator_ = nullptr;
    QTimer* evalTimer_ = nullptr;
    bool isFullScreenMode = true;
    void toggleFullscreen();
    double cur_lat;
    double cur_lon;
    int cur_azi;
    QStringList logLines;
    QString currentLogFileDate;
    QString f2;
    QString f1;
    QString s1;
    QString s2;
    bool isAnd;
    QString fileName;
    bool inferBusy_ = false;

protected:
    void keyPressEvent(QKeyEvent *event) override;

};

#endif // MAINWINDOW_H
