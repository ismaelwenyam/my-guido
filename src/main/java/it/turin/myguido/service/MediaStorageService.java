package it.turin.myguido.service;

import java.io.IOException;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.amazonaws.services.s3.model.S3Object;

import it.turin.myguido.entity.Media;


public interface MediaStorageService {

	void saveMedia(MultipartFile multipartFile, String username) throws IOException;
	void saveCoordinateMedia(List<MultipartFile> multipartFile) throws IOException;
	
	void deleteFile(Long id) throws Exception;
	
	List<Media> getImages();
	
	S3Object getImage (String key) throws IOException;
}
