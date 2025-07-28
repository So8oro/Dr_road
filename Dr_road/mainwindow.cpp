#include "mainwindow.h"
#include "ui_mainwindow.h"
#include "camera_handler.h"

void MainWindow::onDefectDetected(const QImage &img) {
    ui->label_defect->setPixmap(QPixmap::fromImage(img).scaled(
        ui->label_defect->size(),
        Qt::KeepAspectRatio,
        Qt::SmoothTransformation));
}

MainWindow::MainWindow(QWidget *parent)
    : QMainWindow(parent)
    , ui(new Ui::MainWindow)
{
    ui->setupUi(this);

    CameraThread *cameraThread = new CameraThread();

    connect(cameraThread, &CameraThread::defectDetected,
            this, &MainWindow::onDefectDetected);

    connect(cameraThread, &CameraThread::frameReady,
            this, &MainWindow::onFrameReady);  // ÇÁ·¹ÀÓ ½Ç½Ã°£ Ç¥½Ã¿ë ½½·Ô

    cameraThread->start();  // QThread ½ÇÇà
}

MainWindow::~MainWindow() {
    delete ui;
}

void MainWindow::onFrameReady(const QImage &img) {
    ui->label_camera->setPixmap(QPixmap::fromImage(img).scaled(
        ui->label_camera->size(),
        Qt::KeepAspectRatio,
        Qt::SmoothTransformation));
}
