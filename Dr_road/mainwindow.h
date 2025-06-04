#ifndef MAINWINDOW_H
#define MAINWINDOW_H

#pragma once

#include <QMainWindow>
#include <QLabel>
#include <QTextEdit>
#include <QTimer>
#include "camerahandler.h"

QT_BEGIN_NAMESPACE
namespace Ui { class MainWindow; }
QT_END_NAMESPACE

class MainWindow : public QMainWindow
{
    Q_OBJECT

public:
    MainWindow(QWidget *parent = nullptr);
    ~MainWindow();

private slots:
    void updateSensorStatus();
    void appendLog(const QString &message);
    void displayFrame(const QImage &image);

private:
    Ui::MainWindow *ui;
    QLabel *labelVideo;
    QLabel *labelSensor;
    QTextEdit *logViewer;
    QTimer *sensorTimer;
    CameraHandler *camera;
};

#endif // MAINWINDOW_H
