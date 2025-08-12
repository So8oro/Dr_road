
#include <QFile>
#include <QTextStream>
#include <QDateTime>
#include <QDir>
#include "mainwindow.h"
#include "ui_mainwindow.h"
#include "camera_handler.h"
#include "gps_handler.h"
#include "py_evaluator.h"
#include "magnetometer_handler.h"
#include <QKeyEvent>
#include <QDialog>
#include <QDebug>
#include <calendar.h>
#include <QMessageBox>
#include "api_client.h"
#include "json.hpp"

MainWindow::MainWindow(QWidget *parent)
    : QMainWindow(parent)
    , ui(new Ui::MainWindow)
{

    ui->setupUi(this);

    ui->label_camera->setScaledContents(true);
    ui->label_camera->setSizePolicy(QSizePolicy::Expanding, QSizePolicy::Expanding);

    ui->label_defect->setScaledContents(true);
    ui->label_defect->setSizePolicy(QSizePolicy::Expanding, QSizePolicy::Expanding);

    cameraThread = new CameraThread(this);
    gpsHandler = new GpsThread(this);
    magHandler = new MagThread(this);
    evaluator_ = new PyEvaluator(
            "/home/ssafy/1340574/S13P11A104/Dr_road/yolact",   // evaluator.py À§Ä¡
            "/home/ssafy/1340574/S13P11A104/Dr_road/yolact/weights/yolact_mapillary_134_150000.pth",           // weight
            0.60                                        // score ÀÓ°èÄ¡
        );
    connect(cameraThread, &CameraThread::frameReady, this, &MainWindow::onFrameReady);
    connect(gpsHandler, &GpsThread::gpsConnect, this, &MainWindow::onGpsStatusChanged);
    connect(gpsHandler, &GpsThread::gpsUpdated, this, &MainWindow::showGpsdata);
    connect(magHandler, &MagThread::magConnect, this, &MainWindow::onMagStatusChanged);
    connect(magHandler, &MagThread::sendAzimuth, this, &MainWindow::showAzimuth);
    connect(cameraThread, &CameraThread::imageSaved, this,
            [this](const QString& newest /* Ç×»ó /home/ssafy/result/image/frame.jpg */) {

        if (inferBusy_) {
            qDebug() << "[Eval] busy ¡æ skip:" << newest;
            return;
        }
        inferBusy_ = true;

        const QString outDir = "/home/ssafy/result/image/output";  // ¡Ú Ãâ·Â Æú´õ
        QDir().mkpath(outDir);

        QString savedPath;  // inferOneÀÌ ¿ì¼± ÀúÀåÇÑ °æ·Î
        QString err;
        bool ok = evaluator_->inferOne(newest, outDir, &savedPath, &err);

        if (!ok) {
            qDebug() << "[Eval] failed:" << err;
        } else if (savedPath.isEmpty()) {
            qDebug() << "[Eval] no detection";
        } else if (!QFileInfo::exists(savedPath)) {
            qDebug() << "[Eval] saved image not found:" << savedPath;
        } else {
            // ¡Ú ÃÖÁ¾ ÆÄÀÏ¸í: detect_YYYYMMDD_HHmmss_zzz.jpg
            const QString ts = QDateTime::currentDateTime().toString("yyyyMMdd_HHmmss_zzz");

            // ?? ¸¸¾à ³¯Â¥¸¸ ¿øÇÏ¸é ¾Æ·¡ ÁÙ·Î ±³Ã¼:
            // const QString ts = QDate::currentDate().toString("yyyyMMdd");

            const QString finalPath = outDir + "/detect_" + ts + ".jpg";

            // inferOneÀÌ ¸¸µç °á°ú¸¦ ¿øÇÏ´Â ÆÄÀÏ¸íÀ¸·Î ÀÌµ¿(ÀÌ¸§ º¯°æ)
            bool renamed = QFile::rename(savedPath, finalPath);
            if (!renamed) {
                // µ¿ÀÏ ÆÄÀÏ½Ã½ºÅÛÀÌ ¾Æ´Ï°Å³ª ÆÄÀÏ Àá±è µîÀÇ °æ¿ì º¹»ç ÈÄ ¿øº» Á¦°Å ½Ãµµ
                if (QFile::copy(savedPath, finalPath)) {
                    QFile::remove(savedPath);
                    renamed = true;
                }
            }

            if (!renamed) {
                qDebug() << "[Eval] rename/copy failed ¡æ keep original:" << savedPath;
                // ±×·¡µµ UI¿¡´Â º¸¿©ÁÖÀÚ
                QImage result(savedPath);
                if (!result.isNull()) onDefectDetected(result, savedPath);
            } else {
                QImage result(finalPath);
                if (!result.isNull()) onDefectDetected(result, finalPath);
                else qDebug() << "[Eval] final image load failed:" << finalPath;
            }
        }

        inferBusy_ = false;
    });
    cameraThread->start();
    gpsHandler->start();
    magHandler->start();




    // ¾Æ·¡ºÎÅÍ ±âÁ¸ ³¯Â¥/·Î±× Å¸ÀÌ¸Ó´Â À¯Áö
     QString todayStr = QDate::currentDate().toString("yyyyMMdd");
     fileName = QString("/home/ssafy/result/log/system_log_%1.txt").arg(todayStr);
     loadLogFile(fileName);
     ui->tabWidget->setCurrentIndex(0);

     QTimer *timer = new QTimer(this);
     connect(timer, &QTimer::timeout, this, &MainWindow::updateDateTime);
     timer->start(1000);
     updateDateTime();
}

MainWindow::~MainWindow() {
    delete ui;
}


void MainWindow::onFrameReady(const QImage &img) {
    ui->label_camera->setPixmap(QPixmap::fromImage(img));
}

void MainWindow::onDefectDetected(const QImage &img, const QString& imagePath) {
    const QString jsonPath = "/home/ssafy/result/json/boxes.json";
    ui->label_defect->setPixmap(QPixmap::fromImage(img));
    writeLog("Defect detected");

    //sendApiRequest(cur_lat, cur_lon, cur_azi, jsonPath.toStdString(), imagePath.toStdString());

    sendApiRequest(37.4512191, 127.240545, cur_azi, jsonPath.toStdString(), imagePath.toStdString());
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
    if (!ui || !ui->label_azi) {
        qDebug() << "[ERROR] label_azi is null!";
        return;
    }

    if (Azimuth >= 0 && Azimuth <= 360) {
        ui->label_azi->setText(QString::number(Azimuth));
        cur_azi = Azimuth;
    }
    else {
        ui->label_azi->setText("Invalid");
    }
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
    QString todayStr = QDate::currentDate().toString("yyyyMMdd");
    QString filePath = QString("%1/system_log_%2.txt").arg(logDirPath, todayStr);

    QString timeStr = QTime::currentTime().toString("hh:mm:ss");
    QString logLine = QString("[%1] %2").arg(timeStr, message);
    // ÆÄÀÏ¿¡ ·Î±× ¾²±â
    QFile file(filePath);
    if (file.open(QIODevice::Append | QIODevice::Text)) {
        QTextStream out(&file);
        out << logLine << "\n";
        file.close();
    }
    if (todayStr == currentLogFileDate) {
            logLines << logLine;
            ui->log_viewer->appendPlainText(logLine);
        }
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

void MainWindow::on_open_btn_clicked() {
    qDebug() << "on_open_btn_clicked called!";
    CalendarDialog dialog(this);
    dialog.resize(1280, 720);

    if (dialog.exec() == QDialog::Accepted) {
        QDate selected = dialog.selectedDate();
        QString dateStr = selected.toString("yyyyMMdd");
        fileName = QString("/home/ssafy/result/log/system_log_%1.txt").arg(dateStr);

        loadLogFile(fileName);  // ·Î±× ÆÄÀÏ ÀÐ±â
    }
}

void MainWindow::loadLogFile(const QString &filePath) {
    QFile file(filePath);
    if (!file.open(QIODevice::ReadOnly | QIODevice::Text)) {
        QMessageBox::warning(this, "ÆÄÀÏ ¿­±â ¿À·ù", filePath + " ÆÄÀÏÀ» ¿­ ¼ö ¾ø½À´Ï´Ù.");
        return;
    }

    QTextStream in(&file);
    logLines.clear();
    while (!in.atEnd()) {
        logLines << in.readLine();
    }
    ui->log_viewer->setPlainText(logLines.join("\n"));
    file.close();

    // ?? ÆÄÀÏ¸í¿¡¼­ ³¯Â¥ Á¤º¸ ÃßÃâ ÈÄ currentLogFileDate ¾÷µ¥ÀÌÆ®
    QFileInfo info(filePath);
    QString baseName = info.baseName();  // ¿¹: "system_log_20250803"
    QString datePart = baseName.right(8); // ¸¶Áö¸· 8ÀÚ¸® "20250803"
    currentLogFileDate = datePart;
}

void MainWindow::on_search_filter_btn_clicked() {
    loadLogFile(fileName);  // ·Î±× ÆÄÀÏ ÀÐ±â

    // ? ÇöÀç UI »óÅÂ¿¡¼­ ÇÊÅÍ¸µ ¹Ù·Î Àû¿ë
    QString s1 = ui->search1->text();
    QString s2 = ui->search2->text();
    QString f1 = ui->filter1->text();
    QString f2 = ui->filter2->text();
    bool isAnd = ui->and_radio->isChecked();

    set_filter_search(s1, s2, f1, f2, isAnd);
}

void MainWindow::set_filter_search(const QString& search1,
                                   const QString& search2,
                                   const QString& filter1,
                                   const QString& filter2,
                                   bool isAndSearch) {
    QStringList filtered;

    bool hasSearch = !search1.trimmed().isEmpty() || !search2.trimmed().isEmpty();
    bool hasFilter = !filter1.trimmed().isEmpty() || !filter2.trimmed().isEmpty();

    // ?? ¾Æ¹« °Ë»ö¾îµµ ¾ø´Â °æ¿ì: ÀüÃ¼ ·Î±× Ãâ·Â
    if (!hasSearch && !hasFilter) {
        ui->log_viewer->setPlainText(logLines.join("\n"));
        return;
    }

    for (const QString& line : logLines) {
        // ?? ÇÊÅÍ Å°¿öµå Á¶°Ç
        if (!filter1.trimmed().isEmpty() && line.contains(filter1, Qt::CaseInsensitive))
            continue;
        if (!filter2.trimmed().isEmpty() && line.contains(filter2, Qt::CaseInsensitive))
            continue;

        // ?? °Ë»ö Å°¿öµå Á¶°Ç
        bool match = true;
        if (hasSearch) {
            bool contains1 = search1.trimmed().isEmpty() ? true : line.contains(search1, Qt::CaseInsensitive);
            bool contains2 = search2.trimmed().isEmpty() ? true : line.contains(search2, Qt::CaseInsensitive);

            match = isAndSearch ? (contains1 && contains2)
                                : (contains1 || contains2);
        }
        if (match) {
            filtered << line;
        }
    }

    ui->log_viewer->setPlainText(filtered.join("\n"));
}
