
#include <QFile>
#include <QTextStream>
#include <QDateTime>
#include <QDir>
#include "mainwindow.h"
#include "ui_mainwindow.h"
#include "camera_handler.h"
#include "gps_handler.h"
#include "magnetometer_handler.h"
#include <QKeyEvent>

MainWindow::MainWindow(QWidget *parent)
    : QMainWindow(parent)
    , ui(new Ui::MainWindow)
{

    ui->setupUi(this);

    // Ä«¸Þ¶ó QLabel ¼³Á¤ (½Ç½Ã°£ ÇÁ·¹ÀÓ)
    ui->label_camera->setScaledContents(true);
    ui->label_camera->setSizePolicy(QSizePolicy::Expanding, QSizePolicy::Expanding);

    // °áÇÔ ÀÌ¹ÌÁö QLabel ¼³Á¤
    ui->label_defect->setScaledContents(true);
    ui->label_camera->setSizePolicy(QSizePolicy::Expanding, QSizePolicy::Expanding);

    // Ä«¸Þ¶ó ½º·¹µå »ý¼º ¹× ¿¬°á
//    CameraThread *cameraThread = new CameraThread();
//    GpsThread *gpsHandler = new GpsThread();
//    MagThread *magHandler = new MagThread();

    cameraThread = new CameraThread(this);
    gpsHandler = new GpsThread(this);
    magHandler = new MagThread(this);

    connect(cameraThread, &CameraThread::frameReady, this, &MainWindow::onFrameReady);
    connect(cameraThread, &CameraThread::defectDetected, this, &MainWindow::onDefectDetected);
    connect(gpsHandler, &GpsThread::gpsConnect, this, &MainWindow::onGpsStatusChanged);
    connect(gpsHandler, &GpsThread::gpsUpdated, this, &MainWindow::showGpsdata);
    connect(magHandler, &MagThread::magConnect, this, &MainWindow::onMagStatusChanged);
    connect(magHandler, &MagThread::sendAzimuth, this, &MainWindow::showAzimuth);

    cameraThread->start();
    //gpsHandler->start();       // ? ÀÌ ÁÙÀ» Ãß°¡ÇÏ¼¼¿ä (run() ½ÇÇà)
    magHandler->start();       // ? ÀÚ·Â°èµµ ÇÊ¿äÇÏ¸é ½ÃÀÛ


    // ½Ã°£ Ç¥½Ã Å¸ÀÌ¸Ó
    QTimer *timer = new QTimer(this);
    connect(timer, &QTimer::timeout, this, &MainWindow::updateDateTime);
    timer->start(1000);  // 1ÃÊ¸¶´Ù °»½Å
    updateDateTime();     // ÃÊ±â Ç¥½Ã
}

MainWindow::~MainWindow() {
    delete ui;
}

void MainWindow::onFrameReady(const QImage &img) {
    ui->label_camera->setPixmap(QPixmap::fromImage(img));
}

void MainWindow::onDefectDetected(const QImage &img, const QString& imagePath) {
    ui->label_defect->setPixmap(QPixmap::fromImage(img));
    writeLog("Defect detected");
    //sendApiRequest(cur_lat, cur_lon, cur_azi, boxes, 1, imagePath.toStdString());
}

void MainWindow::updateDateTime() {
    QDate today = QDate::currentDate();
    QTime now = QTime::currentTime();
    ui->label_date->setText(today.toString("yyyy-MM-dd"));
    ui->label_time->setText(now.toString("hh:mm:ss"));
}
void MainWindow::onGpsStatusChanged(bool connected) {
    if (connected) {
        ui->label_connect_gps->setText("GPS : ON");
        writeLog("GPS ON");
    } else {
        ui->label_connect_gps->setText("GPS : OFF");
        writeLog("GPS OFF");
    }
}

void MainWindow::onMagStatusChanged(bool connected) {
    if (connected) {
        ui->label_connect_mpu->setText("MPU : ON");
        writeLog("MPU ON");
    } else {
        ui->label_connect_mpu->setText("MPU : OFF");
        writeLog("MPU OFF");
    }
}
void MainWindow::showAzimuth(int Azimuth) {

    if (Azimuth >= 0 && Azimuth <= 360)  // 0µµµµ Æ÷ÇÔµÇµµ·Ï!
    {
        ui->label_azi->setText(QString::number(Azimuth));
        cur_azi = Azimuth;
    }
    else
        ui->label_azi->setText("Invalid");

}
void MainWindow::showGpsdata(double latitude, double longitude) {

    cur_lat = latitude;
    cur_lon = longitude;

    ui->label_lat->setText(QString::number(latitude, 'f', 6));
    ui->label_lon->setText(QString::number(longitude, 'f', 6));

}

void MainWindow::writeLog(const QString& message)
{
    // 1. ·Î±× µð·ºÅä¸® »ý¼º (¾øÀ¸¸é)/home/ssafy/log
    QString logDirPath = "/home/ssafy/result/log";
    QDir dir(logDirPath);
    if (!dir.exists())
        dir.mkpath(".");

    // 2. ³¯Â¥ ±â¹Ý ÆÄÀÏ ÀÌ¸§
    QString dateStr = QDate::currentDate().toString("yyyyMMdd");
    QString filePath = QString("%1/system_log_%2.txt").arg(logDirPath, dateStr);

    // 3. Å¸ÀÓ½ºÅÆÇÁ Æ÷ÇÔ ·Î±× ¸Þ½ÃÁö
    QString timeStr = QTime::currentTime().toString("hh:mm:ss");
    QString logLine = QString("[%1] %2").arg(timeStr, message);
    // ÆÄÀÏ¿¡ ·Î±× ¾²±â
    QFile file(filePath);
    if (file.open(QIODevice::Append | QIODevice::Text)) {
        QTextStream out(&file);
        out << logLine << "\n";
        file.close();
    }

    // UI¿¡ ·Î±× Ç¥½Ã (ÀÚµ¿ ½ºÅ©·Ñ Æ÷ÇÔ)
    ui->log_viewer->appendPlainText(logLine);  // QTextEditÀÌ¸é append(), QPlainTextEditÀÌ¸é appendPlainText()
}
void MainWindow::keyPressEvent(QKeyEvent *event)
{
    if (event->key() == Qt::Key_F11) {
        toggleFullscreen();
    }
}

void MainWindow::toggleFullscreen()
{
    if (isFullScreenMode) {
        showNormal(); // Ã¢ ¸ðµå·Î ÀüÈ¯
        isFullScreenMode = false;
    } else {
        showFullScreen(); // ÀüÃ¼È­¸é ¸ðµå
        isFullScreenMode = true;
    }
}
