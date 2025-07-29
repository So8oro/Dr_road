
#include <QFile>
#include <QTextStream>
#include <QDateTime>
#include <QDir>
#include "mainwindow.h"
#include "ui_mainwindow.h"
#include "camera_handler.h"
#include "gps_handler.h"
#include "magnetometer_handler.h"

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
    CameraThread *cameraThread = new CameraThread();
    GpsThread *gpsHandler = new GpsThread();
    MagThread *magHandler = new MagThread();
    connect(cameraThread, &CameraThread::frameReady, this, &MainWindow::onFrameReady);
    connect(cameraThread, &CameraThread::defectDetected, this, &MainWindow::onDefectDetected);
    connect(gpsHandler, &GpsThread::gpsConnect, this, &MainWindow::onGpsStatusChanged);
    connect(gpsHandler, &GpsThread::gpsUpdated, this, &MainWindow::showGpsdata);
    connect(magHandler, &MagThread::magConnect, this, &MainWindow::onMagStatusChanged);
    connect(magHandler, &MagThread::sendAzimuth, this, &MainWindow::showAzimuth);

    cameraThread->start();
    gpsHandler->start();       // ? ÀÌ ÁÙÀ» Ãß°¡ÇÏ¼¼¿ä (run() ½ÇÇà)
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

void MainWindow::onDefectDetected(const QImage &img) {
    ui->label_defect->setPixmap(QPixmap::fromImage(img));
    writeLog("Defect detected");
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
    if(Azimuth) ui->label_azi->setText(QString::number(Azimuth));
    else ui->label_azi->setText("Not Found");

}
void MainWindow::showGpsdata(double latitude, double longitude) {
    if(latitude)ui->label_lat->setText(QString::number(latitude));
    else ui->label_lat->setText("Not Found");

    if(latitude)ui->label_lon->setText(QString::number(longitude));
    else ui->label_lon->setText("Not Found");

}

void MainWindow::writeLog(const QString& message)
{
    // 1. ·Î±× µð·ºÅä¸® »ý¼º (¾øÀ¸¸é)
    QString logDirPath = "/home/ssafy/log";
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
