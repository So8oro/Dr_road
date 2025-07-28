#include "mainwindow.h"
#include "ui_mainwindow.h"

MainWindow::MainWindow(QWidget *parent)
    : QMainWindow(parent)
    , ui(new Ui::MainWindow)
{
    ui->setupUi(this);

    // OpenCV·Î Ä«¸Þ¶ó ¿­±â
    cap.open(0); // ¶Ç´Â cap.open("nvarguscamerasrc ...") for Jetson

    if (!cap.isOpened()) {
        qDebug("? Ä«¸Þ¶ó ¿­±â ½ÇÆÐ");
        return;
    }

    // Å¸ÀÌ¸Ó ¼³Á¤: 30fps = ¾à 33ms
    timer = new QTimer(this);
    connect(timer, &QTimer::timeout, this, &MainWindow::updateFrame);
    timer->start(50);
}

MainWindow::~MainWindow() {
    delete ui;
    cap.release();
}

void MainWindow::updateFrame() {
    cv::Mat frame;
    cap >> frame;

    if (frame.empty()) return;

    // BGR(OpenCV) ¡æ RGB(Qt)
    cv::cvtColor(frame, frame, cv::COLOR_BGR2RGB);

    // OpenCV Mat ¡æ QImage
    QImage qimg(frame.data, frame.cols, frame.rows, frame.step, QImage::Format_RGB888);

    // QLabel¿¡ Ç¥½Ã
    ui->label_camera->setPixmap(QPixmap::fromImage(qimg).scaled(
        ui->label_camera->size(), Qt::KeepAspectRatio, Qt::SmoothTransformation));
}
