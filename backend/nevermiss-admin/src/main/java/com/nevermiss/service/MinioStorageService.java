package com.nevermiss.service;

import com.nevermiss.service.model.ObjectStorageResult;

import java.io.InputStream;

public interface MinioStorageService {

    ObjectStorageResult upload(String objectName, InputStream inputStream, long objectSize, String contentType);
}
