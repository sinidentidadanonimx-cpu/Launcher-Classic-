QT += cascades
CONFIG += qt warn_on cascades10
TARGET = ClassicLauncher
TEMPLATE = app
LIBS += -lbbsystem

SOURCES += src/main.cpp \
           src/applicationui.cpp

HEADERS += src/applicationui.hpp

DESTDIR = $$PWD/armle-v7

# Cascades QML and resources are packaged as BAR assets by bar-descriptor.xml.
