package com.miku.ray.ui.server.fields

import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import com.google.android.material.textfield.TextInputLayout
import com.miku.ray.AppConfig
import com.miku.ray.R
import com.miku.ray.dto.entities.ProfileItem
import com.miku.ray.enums.NetworkType
import com.miku.ray.extension.nullIfBlank
import com.miku.ray.util.Utils

class TransportFields(private val view: View) {

    private val networks: Array<out String> = view.resources.getStringArray(R.array.networks)
    private val tcpTypes: Array<out String> = view.resources.getStringArray(R.array.header_type_tcp)
    private val kcpAndQuicTypes: Array<out String> = view.resources.getStringArray(R.array.header_type_kcp_and_quic)
    private val grpcModes: Array<out String> = view.resources.getStringArray(R.array.mode_type_grpc)
    private val xhttpMode: Array<out String> = view.resources.getStringArray(R.array.xhttp_mode)
    private val xdriveServices: Array<out String> = view.resources.getStringArray(R.array.xdrive_service)
    private val browserDialerModes: Array<out String> = view.resources.getStringArray(R.array.browser_dialer_mode)

    private val spNetwork: AutoCompleteTextView? = view.findViewById(R.id.sp_network)
    private val spHeaderType: AutoCompleteTextView? = view.findViewById(R.id.sp_header_type)
    private val tilHeaderType: TextInputLayout? = view.findViewById(R.id.til_header_type)
    private val tilRequestHost: TextInputLayout? = view.findViewById(R.id.til_request_host)
    private val tilPath: TextInputLayout? = view.findViewById(R.id.til_path)
    private val etRequestHost: EditText? = view.findViewById(R.id.et_request_host)
    private val etPath: EditText? = view.findViewById(R.id.et_path)
    private val layoutKcp: View? = view.findViewById(R.id.layout_kcp)
    private val etKcpMtu: EditText? = view.findViewById(R.id.et_kcp_mtu)
    private val etKcpTti: EditText? = view.findViewById(R.id.et_kcp_tti)
    private val layoutXdriveSecrets: TextInputLayout? = view.findViewById(R.id.layout_xdrive_secrets)
    private val etXdriveSecrets: EditText? = view.findViewById(R.id.et_xdrive_secrets)
    private val layoutExtra: TextInputLayout? = view.findViewById(R.id.layout_extra)
    private val etExtra: EditText? = view.findViewById(R.id.et_extra)
    private val etFm: EditText? = view.findViewById(R.id.et_fm)
    private val layoutBrowserDialer: TextInputLayout? = view.findViewById(R.id.layout_browser_dialer)
    private val spBrowserDialerMode: AutoCompleteTextView? = view.findViewById(R.id.sp_browser_dialer_mode)

    val extraText: String? get() = etExtra?.text?.toString()
    val finalMaskText: String? get() = etFm?.text?.toString()
    val extraLabelRes: Int
        get() = if (spNetwork?.text?.toString() == NetworkType.XDRIVE.type) {
            R.string.server_lab_xdrive_extra
        } else {
            R.string.server_lab_xhttp_extra
        }

    fun setOnNetworkChanged(onChanged: (network: String) -> Unit) {
        spNetwork?.setOnItemClickListener { parent, _, position, _ ->
            onChanged(parent.getItemAtPosition(position).toString())
        }
    }

    private fun transportTypes(network: String?): Array<out String> = when (network) {
        NetworkType.TCP.type -> tcpTypes
        NetworkType.KCP.type -> kcpAndQuicTypes
        NetworkType.GRPC.type -> grpcModes
        NetworkType.XHTTP.type -> xhttpMode
        NetworkType.XDRIVE.type -> xdriveServices
        else -> arrayOf("---")
    }

    fun updateForNetwork(network: String, config: ProfileItem?) {
        val types = transportTypes(network)
        spHeaderType?.isEnabled = types.size > 1

        val adapter = ArrayAdapter(view.context, android.R.layout.simple_dropdown_item_1line, types)
        spHeaderType?.setAdapter(adapter)

        tilHeaderType?.hint = when (network) {
            NetworkType.GRPC.type -> view.context.getString(R.string.server_lab_mode_type)
            NetworkType.XHTTP.type -> view.context.getString(R.string.server_lab_xhttp_mode)
            NetworkType.XDRIVE.type -> view.context.getString(R.string.server_lab_xdrive_service)
            else -> view.context.getString(R.string.server_lab_head_type)
        }

        val headerTypeStr = when (network) {
            NetworkType.GRPC.type -> config?.mode
            NetworkType.XHTTP.type -> config?.xhttpMode
            NetworkType.XDRIVE.type -> config?.xdriveService?.ifBlank { types.firstOrNull().orEmpty() }
            else -> config?.headerType
        }.orEmpty()

        val typePos = Utils.arrayFind(types, headerTypeStr)
        val finalTypeIndex = if (typePos >= 0) typePos else 0
        spHeaderType?.setText(if (types.isNotEmpty()) types[finalTypeIndex] else "", false)

        // xdrive reaches a storage service, not an HTTP host, so it has no host field.
        tilRequestHost?.visibility = if (network == NetworkType.XDRIVE.type) View.GONE else View.VISIBLE

        etRequestHost?.text = Utils.getEditable(
            when (network) {
                NetworkType.GRPC.type -> config?.authority
                else -> config?.host
            }.orEmpty()
        )
        etPath?.text = Utils.getEditable(
            when (network) {
                NetworkType.KCP.type -> config?.seed
                NetworkType.GRPC.type -> config?.serviceName
                else -> config?.path
            }.orEmpty()
        )

        tilRequestHost?.hint = view.context.getString(
            when (network) {
                NetworkType.TCP.type -> R.string.server_lab_request_host_http
                NetworkType.WS.type -> R.string.server_lab_request_host_ws
                NetworkType.HTTP_UPGRADE.type -> R.string.server_lab_request_host_httpupgrade
                NetworkType.XHTTP.type -> R.string.server_lab_request_host_xhttp
                NetworkType.H2.type -> R.string.server_lab_request_host_h2
                NetworkType.GRPC.type -> R.string.server_lab_request_host_grpc
                else -> R.string.server_lab_request_host
            }
        )

        tilPath?.hint = view.context.getString(
            when (network) {
                NetworkType.KCP.type -> R.string.server_lab_path_kcp
                NetworkType.WS.type -> R.string.server_lab_path_ws
                NetworkType.HTTP_UPGRADE.type -> R.string.server_lab_path_httpupgrade
                NetworkType.XHTTP.type -> R.string.server_lab_path_xhttp
                NetworkType.H2.type -> R.string.server_lab_path_h2
                NetworkType.GRPC.type -> R.string.server_lab_path_grpc
                NetworkType.XDRIVE.type -> R.string.server_lab_xdrive_remote_folder
                else -> R.string.server_lab_path
            }
        )

        etXdriveSecrets?.text = Utils.getEditable(
            if (network == NetworkType.XDRIVE.type) config?.xdriveSecrets.orEmpty() else ""
        )
        layoutXdriveSecrets?.visibility = if (network == NetworkType.XDRIVE.type) View.VISIBLE else View.GONE

        etExtra?.text = Utils.getEditable(
            when (network) {
                NetworkType.XHTTP.type -> config?.xhttpExtra
                NetworkType.XDRIVE.type -> config?.xdriveExtra
                else -> null
            }.orEmpty()
        )
        if (network == NetworkType.XDRIVE.type) {
            layoutExtra?.hint = view.context.getString(R.string.server_lab_xdrive_extra)
            layoutExtra?.helperText = view.context.getString(R.string.server_lab_xdrive_extra_tip)
        } else {
            layoutExtra?.hint = view.context.getString(R.string.server_lab_xhttp_extra)
            layoutExtra?.helperText = view.context.getString(R.string.server_lab_xhttp_extra_tip)
        }
        etFm?.text = Utils.getEditable(config?.finalMask)

        layoutKcp?.visibility = if (network == NetworkType.KCP.type) View.VISIBLE else View.GONE
        etKcpMtu?.text = Utils.getEditable(config?.kcpMtu?.toString().orEmpty())
        etKcpTti?.text = Utils.getEditable(config?.kcpTti?.toString().orEmpty())

        layoutExtra?.visibility = if (network == NetworkType.XHTTP.type || network == NetworkType.XDRIVE.type) {
            View.VISIBLE
        } else {
            View.GONE
        }

        layoutBrowserDialer?.visibility = when (network) {
            NetworkType.WS.type, NetworkType.XHTTP.type -> View.VISIBLE
            else -> View.GONE
        }
    }

    fun bind(config: ProfileItem) {
        val network = Utils.arrayFind(networks, config.network.orEmpty())
        if (network >= 0) {
            spNetwork?.setText(networks[network], false)
            updateForNetwork(networks[network], config)
        } else {
            updateForNetwork("", config)
        }

        val browserDialerMode = Utils.arrayFind(browserDialerModes, config.browserDialerMode.orEmpty())
        if (browserDialerMode >= 0) {
            spBrowserDialerMode?.setText(browserDialerModes[browserDialerMode], false)
        }
    }

    fun clear() {
        if (networks.isNotEmpty()) {
            spNetwork?.setText(networks[0], false)
            updateForNetwork(networks[0], null)
        }
        spBrowserDialerMode?.setText("", false)
    }

    fun save(profileItem: ProfileItem): Boolean {
        val networkPos = Utils.arrayFind(networks, spNetwork?.text.toString())
        if (networkPos < 0) return false

        val selectedNetwork = networks[networkPos]
        val types = transportTypes(selectedNetwork)
        val typePos = Utils.arrayFind(types, spHeaderType?.text.toString())
        if (typePos < 0) return false

        val requestHost = etRequestHost?.text?.toString()?.trim() ?: return false
        val path = etPath?.text?.toString()?.trim() ?: return false
        val isXdrive = selectedNetwork == NetworkType.XDRIVE.type

        profileItem.network = selectedNetwork
        profileItem.headerType = types[typePos]
        profileItem.host = requestHost
        profileItem.path = path
        profileItem.seed = path
        profileItem.quicSecurity = requestHost
        profileItem.quicKey = path
        profileItem.mode = types[typePos]
        profileItem.serviceName = path
        profileItem.authority = requestHost
        profileItem.xhttpMode = types[typePos]
        profileItem.xhttpExtra = if (selectedNetwork == NetworkType.XHTTP.type) extraText?.trim().nullIfBlank() else null
        profileItem.xdriveService = if (isXdrive) types[typePos].ifBlank { AppConfig.XDRIVE_SERVICE_GOOGLE_DRIVE } else null
        profileItem.xdriveSecrets = if (isXdrive) etXdriveSecrets?.text?.toString()?.trim().nullIfBlank() else null
        profileItem.xdriveExtra = if (isXdrive) extraText?.trim().nullIfBlank() else null
        profileItem.finalMask = finalMaskText?.trim()?.nullIfBlank()
        profileItem.kcpMtu = etKcpMtu?.text?.toString()?.toIntOrNull()
        profileItem.kcpTti = etKcpTti?.text?.toString()?.toIntOrNull()

        val browserDialerMode = spBrowserDialerMode?.text?.toString().orEmpty()
        val defaultDialerMode = browserDialerModes.firstOrNull().orEmpty()
        profileItem.browserDialerMode =
        if ((selectedNetwork == NetworkType.WS.type || selectedNetwork == NetworkType.XHTTP.type)
            && browserDialerMode.isNotEmpty()
            && browserDialerMode != defaultDialerMode
        ) {
            browserDialerMode
        } else {
            null
        }

        return true
    }
}
