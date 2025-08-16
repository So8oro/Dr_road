cmake_minimum_required(VERSION 3.5)

project(Dr_road VERSION 0.1 LANGUAGES CXX)

set(CMAKE_INCLUDE_CURRENT_DIR ON)

set(CMAKE_AUTOUIC ON)
set(CMAKE_AUTOMOC ON)
set(CMAKE_AUTORCC ON)

set(CMAKE_CXX_STANDARD 11)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(YOLACT_DIR ${CMAKE_SOURCE_DIR}/yolact)

find_package(Python3 COMPONENTS Interpreter Development REQUIRED)

#add_custom_target(copy_yolact ALL
#  COMMAND ${CMAKE_COMMAND} -E copy_directory ${YOLACT_DIR} ${CMAKE_CURRENT_BINARY_DIR}/yolact
#)
#add_dependencies(${PROJECT_NAME} copy_yolact)

# ? ÇÑ ¹ø¸¸ ¼±¾ð, ÇÊ¿äÇÑ ¸ðµç ¸ðµâ ÇÔ²²
find_package(QT NAMES Qt6 Qt5 REQUIRED COMPONENTS Widgets SerialPort)
find_package(Qt${QT_VERSION_MAJOR} REQUIRED COMPONENTS Widgets SerialPort)
find_package(OpenCV REQUIRED)
find_package(Python3 REQUIRED COMPONENTS Interpreter Development)
find_package(CURL REQUIRED)
find_package(Python3 REQUIRED COMPONENTS Interpreter Development)
include_directories(${Python3_INCLUDE_DIRS})
link_directories(${Python3_LIBRARY_DIRS}) # º¸Åë ÇÊ¿ä ¾øÀ½

set(PROJECT_SOURCES
    main.cpp
    mainwindow.cpp
    mainwindow.h
    mainwindow.ui
    dialog.ui
    gps_handler.cpp
    gps_handler.h
    camera_handler.cpp
    camera_handler.h
    magnetometer_handler.cpp
    magnetometer_handler.h
    gps.h
    com.h
    mag_module.cpp
    mag_module.h
    i2c_helper.cpp
    i2c_helper.h
    python_wrapper.h
    api_client.cpp
    api_client.h
    json.hpp
    calendar.cpp
    calendar.h
    python_bridge.cpp
    python_bridge.h
    py_evaluator.cpp
    py_evaluator.h
    inference_thread.cpp
    inference_thread.h
)

if(${QT_VERSION_MAJOR} GREATER_EQUAL 6)
    qt_add_executable(Dr_road
        MANUAL_FINALIZATION
        ${PROJECT_SOURCES}
    )
else()
    if(ANDROID)
        add_library(Dr_road SHARED
            ${PROJECT_SOURCES}
        )
    else()
        add_executable(Dr_road
            ${PROJECT_SOURCES}
        )
    endif()
endif()

# ? ¿©±â¼­¸¸ ÇÊ¿äÇÑ ¸ðµâ ¸µÅ©
target_link_libraries(Dr_road PRIVATE
    Qt${QT_VERSION_MAJOR}::Widgets
    Qt${QT_VERSION_MAJOR}::SerialPort
    ${OpenCV_LIBS}
    ${CURL_LIBRARY}
    ${Python3_LIBRARIES}
    CURL::libcurl           # ¡Ú ÀÌ·¸°Ô
    Python3::Python         # ¡Ú ÀÌ·¸°Ô


)

set_target_properties(Dr_road PROPERTIES
    MACOSX_BUNDLE_GUI_IDENTIFIER my.example.com
    MACOSX_BUNDLE_BUNDLE_VERSION ${PROJECT_VERSION}
    MACOSX_BUNDLE_SHORT_VERSION_STRING ${PROJECT_VERSION_MAJOR}.${PROJECT_VERSION_MINOR}
    MACOSX_BUNDLE TRUE
    WIN32_EXECUTABLE TRUE
)
add_compile_options("$<$<CXX_COMPILER_ID:MSVC>:/utf-8>")
if(QT_VERSION_MAJOR EQUAL 6)
    qt_finalize_executable(Dr_road)

target_sources(your_app PRIVATE infer_worker.cpp infer_worker.h)
target_include_directories(Dr_road PRIVATE ${Python3_INCLUDE_DIRS})
endif()
