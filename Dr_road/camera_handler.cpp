// camera_thread.cpp

#define slots Q_SLOTS
#include <Python.h>
#undef slots

#include "camera_handler.h"



void CameraThread::run() {
    QString tempPath = "/home/ssafy/result/image/temp/frame.jpg";
    QString saveDir = "/home/ssafy/result/image/detected";

    QDir dir(saveDir);
    if (!dir.exists()) dir.mkpath(".");

    if (!cap.open(0, cv::CAP_V4L2)) {
            qDebug() << "[ERROR] Ä«¸Þ¶ó ¿­±â ½ÇÆÐ";
            return;
        }
    cap.set(cv::CAP_PROP_FRAME_WIDTH, 1280);
    cap.set(cv::CAP_PROP_FRAME_HEIGHT, 1024);

    double actualWidth  = cap.get(cv::CAP_PROP_FRAME_WIDTH);
    double actualHeight = cap.get(cv::CAP_PROP_FRAME_HEIGHT);
    qDebug() << "[INFO]" << actualWidth << "x" << actualHeight;
    QElapsedTimer timer;
    timer.start();

    Py_Initialize();

    PyRun_SimpleString("import sys");
    PyRun_SimpleString("sys.path.append('/home/ssafy/1340574/S13P11A104/Dr_road')");


    while (true) {



        cv::Mat frame = getCameraFrame();

        static bool printedResolution = false;
            if (!printedResolution && !frame.empty()) {
                qDebug() << "[INFO] Camera resolution:"
                         << frame.cols << "x" << frame.rows;
                printedResolution = true;
            }
        emit frameReady(convertToQImage(frame));

        if (timer.elapsed() > 1000) {
            timer.restart();
            cv::imwrite(tempPath.toStdString(), frame);

            PyObject *pName = PyUnicode_FromString("detect");
            PyObject *pModule = PyImport_Import(pName);
            Py_DECREF(pName);

            if (pModule) {
                PyObject *pFunc = PyObject_GetAttrString(pModule, "detect");

                if (pFunc && PyCallable_Check(pFunc)) {
                    PyObject *pArgs = PyTuple_Pack(1, PyUnicode_FromString(tempPath.toStdString().c_str()));
                    PyObject *pValue = PyObject_CallObject(pFunc, pArgs);
                    Py_DECREF(pArgs);

                    if (pValue) {
                        QString result = PyUnicode_AsUTF8(pValue);
                        if (result.contains("defect")) {
                            QString timestamp = QDateTime::currentDateTime().toString("yyyyMMdd_HHmmss");
                            QString savePath = saveDir + "/defect_" + timestamp + ".jpg";
                            QFile::copy(tempPath, savePath);
                            qDebug() << "[DETECT] °áÇÔ ÀÌ¹ÌÁö ÀúÀåµÊ:" << savePath;

                            QImage defectImg(savePath);
                            emit defectDetected(defectImg, savePath);
                        }
                        Py_DECREF(pValue);
                    } else {
                        PyErr_Print();
                    }

                    Py_XDECREF(pFunc);
                } else {
                    PyErr_Print();
                }
                Py_DECREF(pModule);
            } else {
                PyErr_Print();
            }
        }

        QThread::msleep(66);
    }

    Py_Finalize();
}

cv::Mat CameraThread::getCameraFrame() {
    cv::Mat frame;
    cap >> frame;
    return frame;
}

QImage CameraThread::convertToQImage(const cv::Mat& mat) {
    return QImage(mat.data, mat.cols, mat.rows, mat.step, QImage::Format_RGB888).rgbSwapped();
}

CameraThread::CameraThread(QObject *parent)
    : QThread(parent)  // ? ºÎ¸ð Àü´Þ
{
    // ÇÊ¿äÇÏ¸é ÃÊ±âÈ­ ÄÚµå ÀÛ¼º
}
