/****************************************************************************
** Meta object code from reading C++ file 'mainwindow.h'
**
** Created by: The Qt Meta Object Compiler version 67 (Qt 5.15.3)
**
** WARNING! All changes made in this file will be lost!
*****************************************************************************/

#include <memory>
#include "../../../mainwindow.h"
#include <QtCore/qbytearray.h>
#include <QtCore/qmetatype.h>
#if !defined(Q_MOC_OUTPUT_REVISION)
#error "The header file 'mainwindow.h' doesn't include <QObject>."
#elif Q_MOC_OUTPUT_REVISION != 67
#error "This file was generated using the moc from 5.15.3. It"
#error "cannot be used with the include files from this version of Qt."
#error "(The moc has changed too much.)"
#endif

QT_BEGIN_MOC_NAMESPACE
QT_WARNING_PUSH
QT_WARNING_DISABLE_DEPRECATED
struct qt_meta_stringdata_MainWindow_t {
    QByteArrayData data[27];
    char stringdata0[326];
};
#define QT_MOC_LITERAL(idx, ofs, len) \
    Q_STATIC_BYTE_ARRAY_DATA_HEADER_INITIALIZER_WITH_OFFSET(len, \
    qptrdiff(offsetof(qt_meta_stringdata_MainWindow_t, stringdata0) + ofs \
        - idx * sizeof(QByteArrayData)) \
    )
static const qt_meta_stringdata_MainWindow_t qt_meta_stringdata_MainWindow = {
    {
QT_MOC_LITERAL(0, 0, 10), // "MainWindow"
QT_MOC_LITERAL(1, 11, 16), // "onDefectDetected"
QT_MOC_LITERAL(2, 28, 0), // ""
QT_MOC_LITERAL(3, 29, 3), // "img"
QT_MOC_LITERAL(4, 33, 9), // "imagePath"
QT_MOC_LITERAL(5, 43, 12), // "onFrameReady"
QT_MOC_LITERAL(6, 56, 14), // "updateDateTime"
QT_MOC_LITERAL(7, 71, 18), // "onMagStatusChanged"
QT_MOC_LITERAL(8, 90, 7), // "connect"
QT_MOC_LITERAL(9, 98, 18), // "onGpsStatusChanged"
QT_MOC_LITERAL(10, 117, 11), // "showAzimuth"
QT_MOC_LITERAL(11, 129, 16), // "filtered_heading"
QT_MOC_LITERAL(12, 146, 11), // "showGpsdata"
QT_MOC_LITERAL(13, 158, 8), // "latitude"
QT_MOC_LITERAL(14, 167, 9), // "longitude"
QT_MOC_LITERAL(15, 177, 8), // "writeLog"
QT_MOC_LITERAL(16, 186, 7), // "message"
QT_MOC_LITERAL(17, 194, 19), // "on_open_btn_clicked"
QT_MOC_LITERAL(18, 214, 28), // "on_search_filter_btn_clicked"
QT_MOC_LITERAL(19, 243, 11), // "loadLogFile"
QT_MOC_LITERAL(20, 255, 8), // "filePath"
QT_MOC_LITERAL(21, 264, 17), // "set_filter_search"
QT_MOC_LITERAL(22, 282, 7), // "search1"
QT_MOC_LITERAL(23, 290, 7), // "search2"
QT_MOC_LITERAL(24, 298, 7), // "filter1"
QT_MOC_LITERAL(25, 306, 7), // "filter2"
QT_MOC_LITERAL(26, 314, 11) // "isAndSearch"

    },
    "MainWindow\0onDefectDetected\0\0img\0"
    "imagePath\0onFrameReady\0updateDateTime\0"
    "onMagStatusChanged\0connect\0"
    "onGpsStatusChanged\0showAzimuth\0"
    "filtered_heading\0showGpsdata\0latitude\0"
    "longitude\0writeLog\0message\0"
    "on_open_btn_clicked\0on_search_filter_btn_clicked\0"
    "loadLogFile\0filePath\0set_filter_search\0"
    "search1\0search2\0filter1\0filter2\0"
    "isAndSearch"
};
#undef QT_MOC_LITERAL

static const uint qt_meta_data_MainWindow[] = {

 // content:
       8,       // revision
       0,       // classname
       0,    0, // classinfo
      12,   14, // methods
       0,    0, // properties
       0,    0, // enums/sets
       0,    0, // constructors
       0,       // flags
       0,       // signalCount

 // slots: name, argc, parameters, tag, flags
       1,    2,   74,    2, 0x08 /* Private */,
       5,    1,   79,    2, 0x08 /* Private */,
       6,    0,   82,    2, 0x08 /* Private */,
       7,    1,   83,    2, 0x08 /* Private */,
       9,    1,   86,    2, 0x08 /* Private */,
      10,    1,   89,    2, 0x08 /* Private */,
      12,    2,   92,    2, 0x08 /* Private */,
      15,    1,   97,    2, 0x08 /* Private */,
      17,    0,  100,    2, 0x08 /* Private */,
      18,    0,  101,    2, 0x08 /* Private */,
      19,    1,  102,    2, 0x08 /* Private */,
      21,    5,  105,    2, 0x08 /* Private */,

 // slots: parameters
    QMetaType::Void, QMetaType::QImage, QMetaType::QString,    3,    4,
    QMetaType::Void, QMetaType::QImage,    3,
    QMetaType::Void,
    QMetaType::Void, QMetaType::Bool,    8,
    QMetaType::Void, QMetaType::Bool,    8,
    QMetaType::Void, QMetaType::Int,   11,
    QMetaType::Void, QMetaType::Double, QMetaType::Double,   13,   14,
    QMetaType::Void, QMetaType::QString,   16,
    QMetaType::Void,
    QMetaType::Void,
    QMetaType::Void, QMetaType::QString,   20,
    QMetaType::Void, QMetaType::QString, QMetaType::QString, QMetaType::QString, QMetaType::QString, QMetaType::Bool,   22,   23,   24,   25,   26,

       0        // eod
};

void MainWindow::qt_static_metacall(QObject *_o, QMetaObject::Call _c, int _id, void **_a)
{
    if (_c == QMetaObject::InvokeMetaMethod) {
        auto *_t = static_cast<MainWindow *>(_o);
        (void)_t;
        switch (_id) {
        case 0: _t->onDefectDetected((*reinterpret_cast< const QImage(*)>(_a[1])),(*reinterpret_cast< const QString(*)>(_a[2]))); break;
        case 1: _t->onFrameReady((*reinterpret_cast< const QImage(*)>(_a[1]))); break;
        case 2: _t->updateDateTime(); break;
        case 3: _t->onMagStatusChanged((*reinterpret_cast< bool(*)>(_a[1]))); break;
        case 4: _t->onGpsStatusChanged((*reinterpret_cast< bool(*)>(_a[1]))); break;
        case 5: _t->showAzimuth((*reinterpret_cast< int(*)>(_a[1]))); break;
        case 6: _t->showGpsdata((*reinterpret_cast< double(*)>(_a[1])),(*reinterpret_cast< double(*)>(_a[2]))); break;
        case 7: _t->writeLog((*reinterpret_cast< const QString(*)>(_a[1]))); break;
        case 8: _t->on_open_btn_clicked(); break;
        case 9: _t->on_search_filter_btn_clicked(); break;
        case 10: _t->loadLogFile((*reinterpret_cast< const QString(*)>(_a[1]))); break;
        case 11: _t->set_filter_search((*reinterpret_cast< const QString(*)>(_a[1])),(*reinterpret_cast< const QString(*)>(_a[2])),(*reinterpret_cast< const QString(*)>(_a[3])),(*reinterpret_cast< const QString(*)>(_a[4])),(*reinterpret_cast< bool(*)>(_a[5]))); break;
        default: ;
        }
    }
}

QT_INIT_METAOBJECT const QMetaObject MainWindow::staticMetaObject = { {
    QMetaObject::SuperData::link<QMainWindow::staticMetaObject>(),
    qt_meta_stringdata_MainWindow.data,
    qt_meta_data_MainWindow,
    qt_static_metacall,
    nullptr,
    nullptr
} };


const QMetaObject *MainWindow::metaObject() const
{
    return QObject::d_ptr->metaObject ? QObject::d_ptr->dynamicMetaObject() : &staticMetaObject;
}

void *MainWindow::qt_metacast(const char *_clname)
{
    if (!_clname) return nullptr;
    if (!strcmp(_clname, qt_meta_stringdata_MainWindow.stringdata0))
        return static_cast<void*>(this);
    return QMainWindow::qt_metacast(_clname);
}

int MainWindow::qt_metacall(QMetaObject::Call _c, int _id, void **_a)
{
    _id = QMainWindow::qt_metacall(_c, _id, _a);
    if (_id < 0)
        return _id;
    if (_c == QMetaObject::InvokeMetaMethod) {
        if (_id < 12)
            qt_static_metacall(this, _c, _id, _a);
        _id -= 12;
    } else if (_c == QMetaObject::RegisterMethodArgumentMetaType) {
        if (_id < 12)
            *reinterpret_cast<int*>(_a[0]) = -1;
        _id -= 12;
    }
    return _id;
}
QT_WARNING_POP
QT_END_MOC_NAMESPACE
