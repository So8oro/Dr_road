#include "mainwindow.h"
#include <QApplication>

int main(int argc, char *argv[])
{
    QApplication app(argc, argv);
    MainWindow window;

    //window.resize(1280, 720);  // 원하는 크기로
    //window.show();             // 일반 창으로 띄움
			       //
    // 배포용
    window.setWindowFlags(Qt::FramelessWindowHint);
    window.showFullScreen();

    return app.exec();
}
