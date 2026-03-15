package vn.ptithcm.e22.myauction;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import jakarta.annotation.Resource;
import vn.ptithcm.e22.myauction.service.file_storage.FileStorageService;

@SpringBootApplication
@EnableScheduling
public class MyAuctionApplication implements CommandLineRunner {

	@Resource
	FileStorageService fileStorageService;

	public static void main(String[] args) {
		SpringApplication.run(MyAuctionApplication.class, args);
	}

	@Override
	public void run(String... arg) throws Exception {
		// storageService.deleteAll();
		fileStorageService.init();
	}

}
