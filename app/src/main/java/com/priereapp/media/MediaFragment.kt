package com.priereapp.media

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.fragment.app.Fragment
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.priereapp.databinding.FragmentMediaBinding
import com.priereapp.R

class MediaFragment : Fragment() {

    private var _binding: FragmentMediaBinding? = null
    private val binding get() = _binding!!

    private var player: ExoPlayer? = null
    private val vaticanRadioUrl = "https://radio.vaticannews.va/stream-fr"
    private val donBoscoRadioUrl = "http://onair15.xdevel.com:9248/;"
    private val faniryMariaRadioUrl = "https://radio6.pro-fhi.net/live/ECAR%20RADIO%20FANIRY"
    private val ktoTvUrl = "https://www.ktotv.com/direct"

    private var currentStreamUrl: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMediaBinding.inflate(inflater, container, false)
        return binding.root
    }

    @OptIn(UnstableApi::class)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupPlayer()

        binding.btnPlayDonBosco.setOnClickListener {
            playStream(donBoscoRadioUrl, "Radio Don Bosco")
        }

        binding.btnPlayRadio.setOnClickListener {
            playStream(vaticanRadioUrl, "Radio Vatican")
        }

        binding.btnPlayFaniry.setOnClickListener {
            playStream(faniryMariaRadioUrl, "Radio Faniry Maria")
        }

        binding.btnWatchTv.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(ktoTvUrl))
            startActivity(intent)
        }
    }

    private fun setupPlayer() {
        val audioAttributes = androidx.media3.common.AudioAttributes.Builder()
            .setUsage(androidx.media3.common.C.USAGE_MEDIA)
            .setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        // Configuration robuste pour passer outre les protections serveurs
        val dataSourceFactory = androidx.media3.datasource.DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36")
            .setConnectTimeoutMs(30000)
            .setReadTimeoutMs(30000)
            .setAllowCrossProtocolRedirects(true)

        player = ExoPlayer.Builder(requireContext())
            .setAudioAttributes(audioAttributes, true)
            .setMediaSourceFactory(
                androidx.media3.exoplayer.source.DefaultMediaSourceFactory(requireContext())
                    .setDataSourceFactory(dataSourceFactory)
            )
            .build()

        player?.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                updateUiState()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                updateUiState()
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                // Si une erreur survient, on tente une reconnexion automatique silencieuse
                if (error.errorCode == androidx.media3.common.PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED || 
                    error.errorCode == androidx.media3.common.PlaybackException.ERROR_CODE_IO_UNSPECIFIED) {
                    player?.prepare()
                    player?.play()
                } else {
                    android.widget.Toast.makeText(requireContext(), getString(R.string.toast_unstable_stream), android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        })
        
        binding.playerControlView.player = player
    }

    private fun playStream(url: String, title: String) {
        player?.let {
            if (currentStreamUrl == url) {
                if (it.isPlaying) {
                    it.pause()
                } else {
                    it.prepare()
                    it.play()
                }
            } else {
                it.stop()
                it.clearMediaItems()
                currentStreamUrl = url
                
                val mediaItem = androidx.media3.common.MediaItem.Builder()
                    .setUri(url)
                    .setMediaId(title)
                    .apply {
                        if (url.contains("m3u8")) {
                            setMimeType(androidx.media3.common.MimeTypes.APPLICATION_M3U8)
                        }
                    }
                    .build()

                it.setMediaItem(mediaItem)
                it.prepare()
                it.play()
            }
        }
    }

    private fun updateUiState() {
        val isPlaying = player?.isPlaying == true
        val isBuffering = player?.playbackState == Player.STATE_BUFFERING
        
        binding.btnPlayRadio.text = when {
            currentStreamUrl == vaticanRadioUrl && isPlaying -> getString(R.string.btn_stop_vatican)
            currentStreamUrl == vaticanRadioUrl && isBuffering -> getString(R.string.btn_loading_vatican)
            else -> getString(R.string.btn_listen_vatican)
        }
            
        binding.btnPlayDonBosco.text = when {
            currentStreamUrl == donBoscoRadioUrl && isPlaying -> getString(R.string.btn_stop_don_bosco)
            currentStreamUrl == donBoscoRadioUrl && isBuffering -> getString(R.string.btn_loading_don_bosco)
            else -> getString(R.string.btn_listen_don_bosco)
        }

        binding.btnPlayFaniry.text = when {
            currentStreamUrl == faniryMariaRadioUrl && isPlaying -> getString(R.string.btn_stop_faniry)
            currentStreamUrl == faniryMariaRadioUrl && isBuffering -> getString(R.string.btn_loading_faniry)
            else -> getString(R.string.btn_listen_faniry)
        }
    }

    private fun toggleRadio() {
        // Obsolete function, replaced by playStream logic
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        player?.release()
        player = null
        _binding = null
    }
}
