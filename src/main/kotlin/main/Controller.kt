import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import org.springframework.util.StringUtils
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.UUID
@RestController
@RequestMapping("/api")
class Controller {
    @PostMapping("/save")
    fun uploadFile(
        @RequestParam("file") file: MultipartFile
    ) {
        val originalFilename = file.originalFilename
        println("File Uploaded: $originalFilename")

        val newName = UUID.randomUUID().toString() + "." +
                StringUtils.getFilenameExtension(originalFilename)

        val path = Paths.get("gradle/wrapper/image", newName)

        Files.copy(
            file.inputStream,
            path,
            StandardCopyOption.REPLACE_EXISTING
        )
    }
}

