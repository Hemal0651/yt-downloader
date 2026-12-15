package com.phantomstudio.ytdown

import com.phantomstudio.ytdown.engine.YoutubeEngine
import com.phantomstudio.ytdown.model.DownloadItem
import com.phantomstudio.ytdown.model.DownloadStatus
import com.phantomstudio.ytdown.repository.DownloadRepository
import com.phantomstudio.ytdown.util.SongIdentity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SongIdentityTest {

    @Test
    fun extractsVideoIdFromCommonUrlShapes() {
        assertEquals("dQw4w9WgXcQ", YoutubeEngine.extractVideoId("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YoutubeEngine.extractVideoId("https://m.youtube.com/watch?v=dQw4w9WgXcQ&feature=share"))
        assertEquals("dQw4w9WgXcQ", YoutubeEngine.extractVideoId("https://www.youtube.com/watch?app=desktop&v=dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YoutubeEngine.extractVideoId("https://youtu.be/dQw4w9WgXcQ?si=abc123"))
        assertEquals("dQw4w9WgXcQ", YoutubeEngine.extractVideoId("https://music.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YoutubeEngine.extractVideoId("https://www.youtube.com/shorts/dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YoutubeEngine.extractVideoId("https://www.youtube.com/live/dQw4w9WgXcQ?si=x"))
        assertEquals("dQw4w9WgXcQ", YoutubeEngine.extractVideoId("https://www.youtube.com/embed/dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YoutubeEngine.extractVideoId("dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YoutubeEngine.extractVideoId("Watch this https://youtu.be/dQw4w9WgXcQ now"))
        assertNull(YoutubeEngine.extractVideoId("https://www.youtube.com/playlist?list=PL123"))
    }

    @Test
    fun extractsVideoIdFromThumbnail() {
        assertEquals(
            "Y7a9O23IEzw",
            YoutubeEngine.extractVideoIdFromThumbnail("https://img.youtube.com/vi/Y7a9O23IEzw/hqdefault.jpg")
        )
        assertEquals(
            "Y7a9O23IEzw",
            YoutubeEngine.extractVideoIdFromThumbnail("https://i9.ytimg.com/vi_webp/Y7a9O23IEzw/maxresdefault.webp")
        )
        assertNull(YoutubeEngine.extractVideoIdFromThumbnail("https://example.com/image.jpg"))
    }

    @Test
    fun sameSongDifferentUploadsMatch() {
        val a = SongIdentity.fingerprint("KAROL G, Judeline, rusowsky - BbY WOW | Letra")
        val b = SongIdentity.fingerprint(
            "BbY WOW - KAROL G, Judeline, Rusowsky (текст песни) Omar Courtz, FloyyMenor, Cris MJ,... MIX"
        )
        assertTrue(a.matches(b))

        val nazarA = SongIdentity.fingerprint("Nazar Lagi - Goldie Sohel & Asees Kaur")
        val nazarB = SongIdentity.fingerprint(
            "Nazar Lagi - Goldie Sohel & Asees Kaur (Lyrics) | Lyrical Bam Hindi"
        )
        assertTrue(nazarA.matches(nazarB))

        val maulaA = SongIdentity.fingerprint("Maula Mere Maula | Roopkumar Rathod")
        val maulaB = SongIdentity.fingerprint(
            "Maula Mere Maula Lyrics - Roopkumar Rathod • Aankhein Teri Kitni Haseen"
        )
        assertTrue(maulaA.matches(maulaB))
    }

    @Test
    fun differentSongsDoNotMatch() {
        val love = SongIdentity.fingerprint("JMSN - Love Me (Lyrics)")
        val loveNot = SongIdentity.fingerprint("JMSN - Love Me Not")
        assertFalse(love.matches(loveNot))

        val drake = SongIdentity.fingerprint("Drake - Hotline Bling (Lyrics)")
        val jmsn = SongIdentity.fingerprint("JMSN - Love Me (Lyrics)")
        assertFalse(drake.matches(jmsn))
    }

    @Test
    fun versionsStayDistinct() {
        val original = SongIdentity.fingerprint("Starboy")
        val slowed = SongIdentity.fingerprint("Starboy (Slowed + Reverb)")
        assertFalse(original.matches(slowed))

        val liveA = SongIdentity.fingerprint("O Re Piya Live at a Wedding")
        val liveB = SongIdentity.fingerprint("O Re Piya (Live) | Official")
        assertTrue(liveA.matches(liveB))

        val studio = SongIdentity.fingerprint("O Re Piya")
        assertFalse(liveA.matches(studio))
    }

    @Test
    fun repositoryBlocksSameSongWithDifferentVideoId() {
        val existing = DownloadItem(
            id = "existing-bby",
            url = "https://www.youtube.com/watch?v=CUPcD4hNW3k",
            title = "BbY WOW - KAROL G, Judeline, Rusowsky (текст песни) Omar Courtz, FloyyMenor, Cris MJ,... MIX",
            uploader = "Glow Trek",
            thumbnailUrl = "https://img.youtube.com/vi/CUPcD4hNW3k/hqdefault.jpg",
            status = DownloadStatus.COMPLETED,
            filePath = "content://media/external/audio/media/1"
        )
        DownloadRepository.addDownload(existing)
        try {
            val duplicateByReupload = DownloadRepository.findExistingDownload(
                url = "https://www.youtube.com/watch?v=KUEDo0NTCVs",
                title = "KAROL G, Judeline, rusowsky - BbY WOW | Letra",
                thumbnailUrl = "https://i.ytimg.com/vi/KUEDo0NTCVs/hqdefault.jpg"
            )
            assertNotNull(duplicateByReupload)

            // A different song with a similar opening word is still allowed.
            val different = DownloadRepository.findExistingDownload(
                url = "https://www.youtube.com/watch?v=AAAAAAAAAAA",
                title = "JMSN - Love Me (Lyrics)",
                thumbnailUrl = ""
            )
            assertNull(different)

            // Failed downloads never block a retry.
            DownloadRepository.markFailed(existing.id, "test")
            val retry = DownloadRepository.findExistingDownload(
                url = "https://www.youtube.com/watch?v=CUPcD4hNW3k",
                title = existing.title,
                thumbnailUrl = existing.thumbnailUrl
            )
            assertNull(retry)
        } finally {
            DownloadRepository.removeDownload(existing.id)
        }
    }

    @Test
    fun repositoryFallsBackToThumbnailVideoId() {
        val existing = DownloadItem(
            id = "existing-weird-url",
            url = "https://old-share.example/abc",
            title = "Some Old Entry",
            uploader = "neverbadagain",
            thumbnailUrl = "https://img.youtube.com/vi/Y7a9O23IEzw/hqdefault.jpg",
            status = DownloadStatus.COMPLETED,
            filePath = "content://media/external/audio/media/2"
        )
        DownloadRepository.addDownload(existing)
        try {
            val duplicate = DownloadRepository.findExistingDownload(
                url = "https://www.youtube.com/watch?v=Y7a9O23IEzw",
                title = "Completely unrelated label",
                thumbnailUrl = ""
            )
            assertNotNull(duplicate)
        } finally {
            DownloadRepository.removeDownload(existing.id)
        }
    }
}
