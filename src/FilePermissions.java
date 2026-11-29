import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.util.EnumSet;
import java.util.Set;

/**
 * Best-effort "owner only" permissions for files holding secrets (OAuth
 * tokens, the login session, config that may contain a client secret).
 *
 * On a POSIX filesystem (Linux/macOS) this sets the file to {@code 0600}
 * (owner read/write, nothing for group/other). On a non-POSIX filesystem
 * (plain FAT/exFAT, some Windows setups with no POSIX view) there's no
 * equivalent concept to set, so this silently does nothing rather than
 * failing -- the caller's save still succeeds either way. This is
 * defense in depth, not the only protection: callers should still avoid
 * ever printing a raw access/refresh token to stdout.
 */
public final class FilePermissions {
    private FilePermissions() {}

    private static final Set<PosixFilePermission> OWNER_ONLY =
            EnumSet.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE);

    /** Restricts {@code file} to owner read/write only. Never throws; failures are swallowed. */
    public static void restrictToOwner(Path file) {
        try {
            if (Files.getFileAttributeView(file, PosixFileAttributeView.class) != null) {
                Files.setPosixFilePermissions(file, OWNER_ONLY);
            } else {
                // Best-effort fallback for non-POSIX filesystems: at least
                // deny access to "everyone else" via the legacy File API.
                java.io.File f = file.toFile();
                f.setReadable(false, false);
                f.setWritable(false, false);
                f.setReadable(true, true);
                f.setWritable(true, true);
            }
        } catch (IOException | UnsupportedOperationException ignored) {
            // Best-effort: a filesystem that can't express this (or a
            // transient error) shouldn't fail the caller's save.
        }
    }
}
