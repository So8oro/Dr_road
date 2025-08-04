/********************************************************************************
** Form generated from reading UI file 'mainwindow.ui'
**
** Created by: Qt User Interface Compiler version 5.15.3
**
** WARNING! All changes made in this file will be lost when recompiling UI file!
********************************************************************************/

#ifndef UI_MAINWINDOW_H
#define UI_MAINWINDOW_H

#include <QtCore/QVariant>
#include <QtWidgets/QApplication>
#include <QtWidgets/QGridLayout>
#include <QtWidgets/QHBoxLayout>
#include <QtWidgets/QLabel>
#include <QtWidgets/QMainWindow>
#include <QtWidgets/QMenuBar>
#include <QtWidgets/QPlainTextEdit>
#include <QtWidgets/QPushButton>
#include <QtWidgets/QStatusBar>
#include <QtWidgets/QTabWidget>
#include <QtWidgets/QVBoxLayout>
#include <QtWidgets/QWidget>

QT_BEGIN_NAMESPACE

class Ui_MainWindow
{
public:
    QWidget *centralwidget;
    QHBoxLayout *horizontalLayout_3;
    QTabWidget *tabWidget;
    QWidget *tab;
    QGridLayout *gridLayout_2;
    QHBoxLayout *clock_layout;
    QLabel *label_date;
    QLabel *label_time;
    QVBoxLayout *verticalLayout_2;
    QHBoxLayout *videostat;
    QHBoxLayout *horizontalLayout;
    QLabel *label_camera;
    QVBoxLayout *stat;
    QHBoxLayout *long_2;
    QLabel *name_lat;
    QLabel *label_lat;
    QHBoxLayout *lat;
    QLabel *name_lon;
    QLabel *label_lon;
    QHBoxLayout *azi;
    QLabel *name_azi;
    QLabel *label_azi;
    QLabel *label_defect;
    QHBoxLayout *connect;
    QLabel *name_connect;
    QLabel *label_connect_gps;
    QLabel *label_connect_mpu;
    QWidget *tab_2;
    QWidget *verticalLayoutWidget;
    QVBoxLayout *verticalLayout_3;
    QHBoxLayout *horizontalLayout_2;
    QPushButton *date_btn;
    QPushButton *search_btn;
    QPushButton *filter_btn;
    QPlainTextEdit *log_viewer;
    QVBoxLayout *verticalLayout;
    QMenuBar *menubar;
    QStatusBar *statusbar;

    void setupUi(QMainWindow *MainWindow)
    {
        if (MainWindow->objectName().isEmpty())
            MainWindow->setObjectName(QString::fromUtf8("MainWindow"));
        MainWindow->resize(994, 655);
        QSizePolicy sizePolicy(QSizePolicy::Expanding, QSizePolicy::Expanding);
        sizePolicy.setHorizontalStretch(0);
        sizePolicy.setVerticalStretch(0);
        sizePolicy.setHeightForWidth(MainWindow->sizePolicy().hasHeightForWidth());
        MainWindow->setSizePolicy(sizePolicy);
        centralwidget = new QWidget(MainWindow);
        centralwidget->setObjectName(QString::fromUtf8("centralwidget"));
        horizontalLayout_3 = new QHBoxLayout(centralwidget);
        horizontalLayout_3->setObjectName(QString::fromUtf8("horizontalLayout_3"));
        tabWidget = new QTabWidget(centralwidget);
        tabWidget->setObjectName(QString::fromUtf8("tabWidget"));
        QFont font;
        font.setPointSize(33);
        tabWidget->setFont(font);
        tabWidget->setTabShape(QTabWidget::Rounded);
        tab = new QWidget();
        tab->setObjectName(QString::fromUtf8("tab"));
        sizePolicy.setHeightForWidth(tab->sizePolicy().hasHeightForWidth());
        tab->setSizePolicy(sizePolicy);
        gridLayout_2 = new QGridLayout(tab);
        gridLayout_2->setObjectName(QString::fromUtf8("gridLayout_2"));
        clock_layout = new QHBoxLayout();
        clock_layout->setSpacing(1);
        clock_layout->setObjectName(QString::fromUtf8("clock_layout"));
        clock_layout->setContentsMargins(50, -1, 700, -1);
        label_date = new QLabel(tab);
        label_date->setObjectName(QString::fromUtf8("label_date"));
        QFont font1;
        font1.setPointSize(22);
        font1.setBold(false);
        font1.setWeight(50);
        label_date->setFont(font1);

        clock_layout->addWidget(label_date);

        label_time = new QLabel(tab);
        label_time->setObjectName(QString::fromUtf8("label_time"));
        label_time->setFont(font1);

        clock_layout->addWidget(label_time);

        clock_layout->setStretch(0, 1);
        clock_layout->setStretch(1, 1);

        gridLayout_2->addLayout(clock_layout, 2, 0, 1, 1);

        verticalLayout_2 = new QVBoxLayout();
        verticalLayout_2->setObjectName(QString::fromUtf8("verticalLayout_2"));
        videostat = new QHBoxLayout();
        videostat->setObjectName(QString::fromUtf8("videostat"));
        horizontalLayout = new QHBoxLayout();
        horizontalLayout->setObjectName(QString::fromUtf8("horizontalLayout"));

        videostat->addLayout(horizontalLayout);

        label_camera = new QLabel(tab);
        label_camera->setObjectName(QString::fromUtf8("label_camera"));
        sizePolicy.setHeightForWidth(label_camera->sizePolicy().hasHeightForWidth());
        label_camera->setSizePolicy(sizePolicy);
        label_camera->setStyleSheet(QString::fromUtf8("background-color: rgb(255, 255, 255);"));
        label_camera->setScaledContents(true);

        videostat->addWidget(label_camera);

        stat = new QVBoxLayout();
        stat->setSpacing(15);
        stat->setObjectName(QString::fromUtf8("stat"));
        long_2 = new QHBoxLayout();
        long_2->setObjectName(QString::fromUtf8("long_2"));
        name_lat = new QLabel(tab);
        name_lat->setObjectName(QString::fromUtf8("name_lat"));
        QFont font2;
        font2.setPointSize(22);
        name_lat->setFont(font2);

        long_2->addWidget(name_lat);

        label_lat = new QLabel(tab);
        label_lat->setObjectName(QString::fromUtf8("label_lat"));
        label_lat->setFont(font2);

        long_2->addWidget(label_lat);

        long_2->setStretch(0, 2);
        long_2->setStretch(1, 2);

        stat->addLayout(long_2);

        lat = new QHBoxLayout();
        lat->setObjectName(QString::fromUtf8("lat"));
        name_lon = new QLabel(tab);
        name_lon->setObjectName(QString::fromUtf8("name_lon"));
        sizePolicy.setHeightForWidth(name_lon->sizePolicy().hasHeightForWidth());
        name_lon->setSizePolicy(sizePolicy);
        name_lon->setFont(font2);
        name_lon->setScaledContents(true);

        lat->addWidget(name_lon);

        label_lon = new QLabel(tab);
        label_lon->setObjectName(QString::fromUtf8("label_lon"));
        sizePolicy.setHeightForWidth(label_lon->sizePolicy().hasHeightForWidth());
        label_lon->setSizePolicy(sizePolicy);
        label_lon->setFont(font2);
        label_lon->setScaledContents(true);

        lat->addWidget(label_lon);

        lat->setStretch(0, 2);
        lat->setStretch(1, 2);

        stat->addLayout(lat);

        azi = new QHBoxLayout();
        azi->setObjectName(QString::fromUtf8("azi"));
        name_azi = new QLabel(tab);
        name_azi->setObjectName(QString::fromUtf8("name_azi"));
        sizePolicy.setHeightForWidth(name_azi->sizePolicy().hasHeightForWidth());
        name_azi->setSizePolicy(sizePolicy);
        name_azi->setFont(font2);
        name_azi->setScaledContents(true);

        azi->addWidget(name_azi);

        label_azi = new QLabel(tab);
        label_azi->setObjectName(QString::fromUtf8("label_azi"));
        sizePolicy.setHeightForWidth(label_azi->sizePolicy().hasHeightForWidth());
        label_azi->setSizePolicy(sizePolicy);
        label_azi->setFont(font2);
        label_azi->setScaledContents(true);

        azi->addWidget(label_azi);

        azi->setStretch(0, 2);
        azi->setStretch(1, 2);

        stat->addLayout(azi);

        label_defect = new QLabel(tab);
        label_defect->setObjectName(QString::fromUtf8("label_defect"));
        sizePolicy.setHeightForWidth(label_defect->sizePolicy().hasHeightForWidth());
        label_defect->setSizePolicy(sizePolicy);
        label_defect->setFrameShape(QFrame::Box);
        label_defect->setScaledContents(true);
        label_defect->setMargin(10);

        stat->addWidget(label_defect);

        stat->setStretch(0, 1);
        stat->setStretch(1, 1);
        stat->setStretch(2, 1);
        stat->setStretch(3, 10);

        videostat->addLayout(stat);

        videostat->setStretch(1, 4);
        videostat->setStretch(2, 2);

        verticalLayout_2->addLayout(videostat);

        connect = new QHBoxLayout();
        connect->setSpacing(2);
        connect->setObjectName(QString::fromUtf8("connect"));
        connect->setContentsMargins(500, -1, -1, -1);
        name_connect = new QLabel(tab);
        name_connect->setObjectName(QString::fromUtf8("name_connect"));
        QFont font3;
        font3.setPointSize(22);
        font3.setBold(true);
        font3.setWeight(75);
        name_connect->setFont(font3);

        connect->addWidget(name_connect);

        label_connect_gps = new QLabel(tab);
        label_connect_gps->setObjectName(QString::fromUtf8("label_connect_gps"));
        label_connect_gps->setFont(font3);

        connect->addWidget(label_connect_gps);

        label_connect_mpu = new QLabel(tab);
        label_connect_mpu->setObjectName(QString::fromUtf8("label_connect_mpu"));
        label_connect_mpu->setFont(font3);

        connect->addWidget(label_connect_mpu);

        connect->setStretch(0, 10);
        connect->setStretch(1, 5);
        connect->setStretch(2, 5);

        verticalLayout_2->addLayout(connect);

        verticalLayout_2->setStretch(0, 5);

        gridLayout_2->addLayout(verticalLayout_2, 13, 0, 1, 1);

        tabWidget->addTab(tab, QString());
        tab_2 = new QWidget();
        tab_2->setObjectName(QString::fromUtf8("tab_2"));
        verticalLayoutWidget = new QWidget(tab_2);
        verticalLayoutWidget->setObjectName(QString::fromUtf8("verticalLayoutWidget"));
        verticalLayoutWidget->setGeometry(QRect(10, 10, 941, 491));
        verticalLayout_3 = new QVBoxLayout(verticalLayoutWidget);
        verticalLayout_3->setObjectName(QString::fromUtf8("verticalLayout_3"));
        verticalLayout_3->setContentsMargins(0, 0, 0, 0);
        horizontalLayout_2 = new QHBoxLayout();
        horizontalLayout_2->setObjectName(QString::fromUtf8("horizontalLayout_2"));
        date_btn = new QPushButton(verticalLayoutWidget);
        date_btn->setObjectName(QString::fromUtf8("date_btn"));

        horizontalLayout_2->addWidget(date_btn);

        search_btn = new QPushButton(verticalLayoutWidget);
        search_btn->setObjectName(QString::fromUtf8("search_btn"));

        horizontalLayout_2->addWidget(search_btn);

        filter_btn = new QPushButton(verticalLayoutWidget);
        filter_btn->setObjectName(QString::fromUtf8("filter_btn"));

        horizontalLayout_2->addWidget(filter_btn);


        verticalLayout_3->addLayout(horizontalLayout_2);

        log_viewer = new QPlainTextEdit(verticalLayoutWidget);
        log_viewer->setObjectName(QString::fromUtf8("log_viewer"));

        verticalLayout_3->addWidget(log_viewer);

        tabWidget->addTab(tab_2, QString());

        horizontalLayout_3->addWidget(tabWidget);

        verticalLayout = new QVBoxLayout();
        verticalLayout->setObjectName(QString::fromUtf8("verticalLayout"));

        horizontalLayout_3->addLayout(verticalLayout);

        MainWindow->setCentralWidget(centralwidget);
        menubar = new QMenuBar(MainWindow);
        menubar->setObjectName(QString::fromUtf8("menubar"));
        menubar->setGeometry(QRect(0, 0, 994, 22));
        MainWindow->setMenuBar(menubar);
        statusbar = new QStatusBar(MainWindow);
        statusbar->setObjectName(QString::fromUtf8("statusbar"));
        MainWindow->setStatusBar(statusbar);

        retranslateUi(MainWindow);

        tabWidget->setCurrentIndex(1);


        QMetaObject::connectSlotsByName(MainWindow);
    } // setupUi

    void retranslateUi(QMainWindow *MainWindow)
    {
        MainWindow->setWindowTitle(QCoreApplication::translate("MainWindow", "MainWindow", nullptr));
        label_date->setText(QCoreApplication::translate("MainWindow", "date", nullptr));
        label_time->setText(QCoreApplication::translate("MainWindow", "clock", nullptr));
        label_camera->setText(QCoreApplication::translate("MainWindow", " camera streaming", nullptr));
        name_lat->setText(QCoreApplication::translate("MainWindow", "Latitude", nullptr));
        label_lat->setText(QCoreApplication::translate("MainWindow", "Not found", nullptr));
        name_lon->setText(QCoreApplication::translate("MainWindow", "Longitude", nullptr));
        label_lon->setText(QCoreApplication::translate("MainWindow", "Not found", nullptr));
        name_azi->setText(QCoreApplication::translate("MainWindow", "Azimuth", nullptr));
        label_azi->setText(QCoreApplication::translate("MainWindow", "Not found", nullptr));
        label_defect->setText(QCoreApplication::translate("MainWindow", "defected road img", nullptr));
        name_connect->setText(QCoreApplication::translate("MainWindow", "connect :", nullptr));
        label_connect_gps->setText(QCoreApplication::translate("MainWindow", "gps", nullptr));
        label_connect_mpu->setText(QCoreApplication::translate("MainWindow", "mpu", nullptr));
        tabWidget->setTabText(tabWidget->indexOf(tab), QCoreApplication::translate("MainWindow", "state", nullptr));
        date_btn->setText(QCoreApplication::translate("MainWindow", "date", nullptr));
        search_btn->setText(QCoreApplication::translate("MainWindow", "search", nullptr));
        filter_btn->setText(QCoreApplication::translate("MainWindow", "PushButton", nullptr));
        tabWidget->setTabText(tabWidget->indexOf(tab_2), QCoreApplication::translate("MainWindow", "log", nullptr));
    } // retranslateUi

};

namespace Ui {
    class MainWindow: public Ui_MainWindow {};
} // namespace Ui

QT_END_NAMESPACE

#endif // UI_MAINWINDOW_H
