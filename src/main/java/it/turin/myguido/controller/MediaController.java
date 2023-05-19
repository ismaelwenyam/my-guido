package it.turin.myguido.controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.S3Object;

import it.turin.myguido.entity.Media;
import it.turin.myguido.entity.User;
import it.turin.myguido.payload.response.ApiResponseCustom;
import it.turin.myguido.payload.response.ResponseEntityHandler;
import it.turin.myguido.repository.MediaRepository;
import it.turin.myguido.service.MediaStorageServiceImpl;
import it.turin.myguido.service.UserService;
import it.turin.myguido.utilities.Constants;

@RestController
public class MediaController {

	@Autowired UserService userService;
	@Autowired MediaRepository mediaRepository;
	@Autowired AmazonS3 s3Client;
	@Autowired MediaStorageServiceImpl mediaStorageServiceImpl;
	
	@GetMapping("private/get-my-profile-image")
	@PreAuthorize("hasRole ('USER')")
	public ResponseEntity<ApiResponseCustom> getMyProfileImage (
			HttpServletRequest request
			){
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		User user = userService.getAuthenticatedUser();
		Optional<Media> image = mediaRepository.findByFileName(user.getUserName());
		if(!image.isPresent()) {
			response.setMsg("Image not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		String key = Constants.USER_PROFILE_IMAGE_FOLDER + image.get().getFileName() + "." + image.get().getFileExtention();
		S3Object imageObject = null;
		try {
			imageObject = mediaStorageServiceImpl.getImage(key);
		} catch (IOException e) {
			e.printStackTrace();
		}
		response.setMsg(imageObject.getObjectContent());
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@GetMapping("private/get-coordinate-image")
	@PreAuthorize("hasRole ('USER') ")
	public ResponseEntity<ApiResponseCustom> getCoordinateImage (
			@RequestParam @NotBlank @NotEmpty @NotNull String fileName,
			HttpServletRequest request) {
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		Optional<Media> image = mediaRepository.findByFileName(fileName);
		if(!image.isPresent()) {
			response.setMsg("Image not found");
			response.setStatus(HttpStatus.NOT_FOUND);
			return response.getResponseEntity();
		}
		String key = Constants.PACKAGE_COORDINATE_MEDIA_FOLDER + image.get().getFileName() + "." + image.get().getFileExtention();
		S3Object imageObject = null;
		try {
			imageObject = mediaStorageServiceImpl.getImage(key);
		} catch (IOException e) {
			e.printStackTrace();
		}
		response.setMsg(imageObject.getObjectContent());
		response.setStatus(HttpStatus.OK);
		return response.getResponseEntity();
	}
	
	@PostMapping("private/save-media-files")
	@PreAuthorize("hasRole ('USER')")
	public ResponseEntity<ApiResponseCustom> saveMediaFiles (
			@RequestParam (required = false) List<MultipartFile> files,
			HttpServletRequest request
			) {
		System.out.println("START - MediaController - saveMediaFiles");
		ResponseEntityHandler response = new ResponseEntityHandler(request);
		try {
			mediaStorageServiceImpl.saveCoordinateMedia(files);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			response.setMsg("Something went wrong in saving media files");
			response.setStatus(HttpStatus.OK);
			return response.getResponseEntity();
			
		}
		response.setMsg("Media files saved successfully");
		response.setStatus(HttpStatus.OK);
		System.out.println("START - MediaController - saveMediaFiles");
		return response.getResponseEntity();
	}
}
