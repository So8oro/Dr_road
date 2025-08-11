#pragma once
#include <QString>

bool PyDetect_Init(const QString& moduleDir, const QString& moduleName);
bool PyDetect_CallInit(const QString& weights,
                       const QString& cfgName,
                       bool useCuda,
                       double scoreTh);
bool PyDetect_PredictPath(const QString& inPath, const QString& outPath);
void PyDetect_Finalize();

// --- Ãß°¡: ºÎÆ®½ºÆ®·¦ / ¼Ë´Ù¿î ·¡ÆÛ ---
bool PyBootstrapOnce();   // ÇÁ·Î¼¼½º ½ÃÀÛ ½Ã 1È¸ È£Ãâ(¼±ÅÃ)
void PyShutdownOnce();    // Á¾·á ½Ã 1È¸ È£Ãâ(¼±ÅÃ)
