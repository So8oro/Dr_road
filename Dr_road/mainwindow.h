#ifndef MAINWINDOW_H
#define MAINWINDOW_H

#include <QMainWindow>
#include <QTimer>
#include <QImage>
#include <QPixmap>
#include <opencv2/opencv.hpp>

QT_BEGIN_NAMESPACE
namespace Ui { class MainWindow; }
QT_END_NAMESPACE

class MainWindow : public QMainWindow {
    Q_OBJECT

public:
    MainWindow(QWidget *parent = nullptr);
    ~MainWindow();

private slots:
    void updateFrame();  // Ä«¸Þ¶ó ÇÁ·¹ÀÓ ¾÷µ¥ÀÌÆ®¿ë ½½·Ô

private:
    Ui::MainWindow *ui;
    cv::VideoCapture cap;
    QTimer *timer;
};

#endif // MAINWINDOW_H
