package vn.ptithcm.e22.myauction.service.file_storage;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageServiceImpl implements FileStorageService {
    private final Path root = Paths.get("./src/main/resources/static/uploads");
    private String fileName = null;

    @Override
    public void init() {
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize folder for upload!");
        }
    }

    /*
     * have two Exceptions:
     * - Runitme Exception
     * 
     */
    @Override
    public void save(MultipartFile file) throws RuntimeException, Exception {
        try {
            String originalFilename = file.getOriginalFilename();
            String finalFilename = originalFilename;
            Path targetPath = this.root.resolve(finalFilename);

            // Check if file already exists and generate unique name
            int counter = 1;
            while (Files.exists(targetPath)) {
                String name = originalFilename.substring(0, originalFilename.lastIndexOf('.'));
                String extension = originalFilename.substring(originalFilename.lastIndexOf('.'));
                finalFilename = name + "_" + counter + extension;
                targetPath = this.root.resolve(finalFilename);
                counter++;
            }

            Files.copy(file.getInputStream(), targetPath);
            fileName = finalFilename;

        } catch (IOException e) {
            throw new RuntimeException("Could not save file: " + e.getMessage());
        }
    }

    @Override
    public Resource load(String filename) {
        try {
            Path file = root.resolve(filename);
            Resource resource = new UrlResource(file.toUri());

            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("Could not read the file!");
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Error: " + e.getMessage());
        }
    }

    @Override
    public void deleteAll() {
        FileSystemUtils.deleteRecursively(root.toFile());
    }

    @Override
    public Stream<Path> loadAll() {
        try {
            return Files.walk(this.root, 1).filter(path -> !path.equals(this.root)).map(this.root::relativize);
        } catch (IOException e) {
            throw new RuntimeException("Could not load the files!");
        }
    }

    public String getFileName() {
        return fileName;
    }

}
