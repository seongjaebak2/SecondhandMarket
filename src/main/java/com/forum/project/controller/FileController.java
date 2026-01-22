package com.forum.project.controller;

import com.forum.project.entity.FileEntity;
import com.forum.project.service.FileService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

@Controller
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    /**
     * 파일 확장자를 기반으로 적절한 Media Type을 결정합니다.
     * 이미지 파일은 해당 MIME 타입을, 그 외는 다운로드를 위한 application/octet-stream을 반환합니다.
     */
    private MediaType getMediaTypeForFileName(String fileName) {
        String lowerCaseFileName = fileName.toLowerCase();
        if (lowerCaseFileName.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        } else if (lowerCaseFileName.endsWith(".jpg") || lowerCaseFileName.endsWith(".jpeg")) {
            return MediaType.IMAGE_JPEG;
        } else if (lowerCaseFileName.endsWith(".gif")) {
            return MediaType.IMAGE_GIF;
        }
        // 기본값: 브라우저가 다운로드하도록 처리 (비-이미지 파일)
        return MediaType.APPLICATION_OCTET_STREAM;
    }

    /**
     * 파일 다운로드 및 이미지 표시 처리 엔드포인트
     * URL: /file/download?fileId={fileId}
     */
    @GetMapping("/file/download")
    public ResponseEntity<Resource> downloadFile(@RequestParam Long fileId) {
        try {
            // 1. DB에서 파일 정보 조회
            FileEntity file = fileService.getFileById(fileId);
            if (file == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "파일 정보(ID: " + fileId + ")를 찾을 수 없습니다.");
            }

            // 2. 서버의 물리적 파일을 Resource 객체로 로드
            // (FileServiceImpl에 구현된 getFileResource 사용을 가정)
            Resource resource = fileService.getFileResource(file.getStoredFileName());

            // 3. 파일의 MIME 타입 결정
            MediaType mediaType = getMediaTypeForFileName(file.getOriginalFileName());

            // 4. 파일 이름 인코딩 (한글 파일명 문제 해결)
            String encodedFileName = UriUtils.encode(file.getOriginalFileName(), StandardCharsets.UTF_8);

            // 5. Content-Disposition 설정:
            //    - 이미지 파일이면 'inline'으로 설정하여 브라우저에 표시되도록 유도
            //    - 그 외 파일은 'attachment'로 설정하여 다운로드 유도
            // [핵심 수정 부분]
            String dispositionType = mediaType.getType().startsWith("image") ? "inline" : "attachment";
            String contentDisposition = dispositionType + "; filename=\"" + encodedFileName + "\"";

            // 6. ResponseEntity로 응답 생성 및 반환
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                    .contentType(mediaType) // [핵심 수정 부분] 결정된 MIME 타입 사용
                    .body(resource);

        } catch (RuntimeException e) {
            // 파일 찾기 또는 읽기 실패 시
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "요청한 파일을 서버에서 찾을 수 없습니다.", e);
        } catch (Exception e) {
            // 기타 오류 발생 시 500 (Internal Server Error)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "파일 다운로드 중 오류가 발생했습니다.", e);
        }
    }
}