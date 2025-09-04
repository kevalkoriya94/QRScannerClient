package com.rvsolution.qrcodegenerator.action.wifi;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiNetworkSuggestion;
import android.os.AsyncTask;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import com.google.mlkit.vision.barcode.common.Barcode;
import com.rvsolution.qrcodegenerator.App;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.regex.Pattern;


public final class WifiConfigManager extends AsyncTask<Barcode.WiFi, Object, Object> {

    private static final String TAG = WifiConfigManager.class.getSimpleName();

    private static final Pattern HEX_DIGITS = Pattern.compile("[0-9A-Fa-f]+");

    private final WifiManager wifiManager;

    public WifiConfigManager(WifiManager wifiManager) {
        this.wifiManager = wifiManager;
    }

    @Override
    protected Object doInBackground(Barcode.WiFi... args) {
        Barcode.WiFi theWifiResult = args[0];
        // Start WiFi, otherwise nothing will work
        if (!wifiManager.isWifiEnabled()) {
            Log.i(TAG, "Enabling wi-fi...");
            if (wifiManager.setWifiEnabled(true)) {
                Log.i(TAG, "Wi-fi enabled");
            } else {
                Log.w(TAG, "Wi-fi could not be enabled!");
                return null;
            }
            // This happens very quickly, but need to wait for it to enable. A little busy wait?
            int count = 0;
            while (!wifiManager.isWifiEnabled()) {
                if (count >= 10) {
                    Log.i(TAG, "Took too long to enable wi-fi, quitting");
                    return null;
                }
                Log.i(TAG, "Still waiting for wi-fi to enable...");
                try {
                    Thread.sleep(1000L);
                } catch (InterruptedException ie) {
                    // continue
                }
                count++;
            }
        }
        int networkTypeString = theWifiResult.getEncryptionType();
//        NetworkType networkType;
//        try {
//            networkType = NetworkType.forIntentValue(networkTypeString);
//        } catch (IllegalArgumentException ignored) {
//            Log.w(TAG, "Bad network type; see NetworkType values: " + networkTypeString);
//            return null;
//        }
        if (theWifiResult.getEncryptionType() == Barcode.WiFi.TYPE_OPEN) {
            changeNetworkUnEncrypted(wifiManager, theWifiResult);
        } else {
            String password = theWifiResult.getPassword();

            System.out.println(">>>>>>>password : " + password);

            if (password != null && !password.isEmpty()) {
                if (theWifiResult.getEncryptionType() == Barcode.WiFi.TYPE_WEP) {
                    changeNetworkWEP(wifiManager, theWifiResult);
                } else if (theWifiResult.getEncryptionType() == Barcode.WiFi.TYPE_WPA) {
                    changeNetworkWPA(wifiManager, theWifiResult);
                }
            }
        }
        return null;
    }

    /**
     * Update the network: either create a new network or modify an existing network
     *
     * @param config     the new network configuration
     * @param wifiResult
     */
    private static void updateNetwork(WifiManager wifiManager, WifiConfiguration config, Barcode.WiFi wifiResult) {
        WifiNetworkSuggestion.Builder wifiNetworkSuggestionBuilder1 = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            wifiNetworkSuggestionBuilder1 = new WifiNetworkSuggestion.Builder();
            wifiNetworkSuggestionBuilder1.setSsid(wifiResult.getSsid());
            wifiNetworkSuggestionBuilder1.setWpa2Passphrase(wifiResult.getPassword());
            WifiNetworkSuggestion wifiNetworkSuggestion = wifiNetworkSuggestionBuilder1.build();
            List<WifiNetworkSuggestion> list = new ArrayList<>();
            list.add(wifiNetworkSuggestion);
//        wifiManager = (WifiManager) App.getInstance().getSystemService(Context.WIFI_SERVICE);
            wifiManager.removeNetworkSuggestions(new ArrayList<WifiNetworkSuggestion>());
            wifiManager.addNetworkSuggestions(list);

            Integer foundNetworkID = findNetworkInExistingConfig(wifiManager, config.SSID);
            if (foundNetworkID != null) {
                Log.i(TAG, "Removing old configuration for network " + config.SSID);
                wifiManager.removeNetwork(foundNetworkID);
                wifiManager.saveConfiguration();
            }
            int networkId = wifiManager.addNetwork(config);
            if (networkId >= 0) {
                // Try to disable the current network and start a new one.
                if (wifiManager.enableNetwork(networkId, true)) {
                    Log.i(TAG, "Associating to network " + config.SSID);
                    wifiManager.saveConfiguration();
                } else {
                    Log.w(TAG, "Failed to enable network " + config.SSID);
                }
            } else {
                Log.w(TAG, "Unable to add network " + config.SSID);
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (ActivityCompat.checkSelfPermission(App.getInstance(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return;
                }
                wifiManager.addSuggestionConnectionStatusListener(runnable -> {
//                        Toast.makeText(App.getInstance(), "Wifi conn2ected.", Toast.LENGTH_SHORT).show();
                }, new WifiManager.SuggestionConnectionStatusListener() {
                    @Override
                    public void onConnectionStatus(@NonNull WifiNetworkSuggestion wifiManager2, int i) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            wifiManager.enableNetwork(wifiManager2.getSubscriptionId(), true);
                        }
//                        Toast.makeText(App.getInstance(), "Wifi connected.", Toast.LENGTH_SHORT).show();
                    }
                });

            }
        } else {
            Integer foundNetworkID = findNetworkInExistingConfig(wifiManager, config.SSID);
            if (foundNetworkID != null) {
                Log.i(TAG, "Removing old configuration for network " + config.SSID);
                wifiManager.removeNetwork(foundNetworkID);
                wifiManager.saveConfiguration();
            }
            int networkId = wifiManager.addNetwork(config);
            if (networkId >= 0) {
                // Try to disable the current network and start a new one.
                if (wifiManager.enableNetwork(networkId, true)) {
                    Log.i(TAG, "Associating to network " + config.SSID);
                    wifiManager.saveConfiguration();
                } else {
                    Log.w(TAG, "Failed to enable network " + config.SSID);
                }
            } else {
                Log.w(TAG, "Unable to add network " + config.SSID);
            }

        }


//        wifiManager.addSuggestionConnectionStatusListener(new Executor() {
//            @Override
//            public void execute(Runnable runnable) {
//
//            }
//        }, new WifiManager.SuggestionConnectionStatusListener() {
//            @Override
//            public void onConnectionStatus(@NonNull WifiNetworkSuggestion wifiManager2, int i) {
//
//                wifiManager.enableNetwork(wifiManager2.getSubscriptionId(), true);
//
//            }
//        });


//        WifiNetworkSpecifier.Builder builder = new WifiNetworkSpecifier.Builder();
//        builder.setSsid(wifiResult.getSsid());
//        builder.setWpa2Passphrase(wifiResult.getPassword());
//
//        WifiNetworkSpecifier wifiNetworkSpecifier = builder.build();
//
//        NetworkRequest.Builder networkRequestBuilder1 = new NetworkRequest.Builder();
//        networkRequestBuilder1.addTransportType(NetworkCapabilities.TRANSPORT_WIFI);
//        networkRequestBuilder1.setNetworkSpecifier(wifiNetworkSpecifier);


//        ConnectivityManager.NetworkCallback networkCallback = new ConnectivityManager.NetworkCallback() {
//            @Override
//            public void onAvailable(@NonNull Network network) {
////                OnNetworkConnected();
//                super.onAvailable(network);
//            }
//        };
//
//        NetworkRequest nr = networkRequestBuilder1.build();
//        ConnectivityManager cm = (ConnectivityManager) App.getInstance().getSystemService(Context.CONNECTIVITY_SERVICE);
//        cm.requestNetwork(nr, networkCallback);


//        final WifiNetworkSpecifier specifier =
//                new WifiNetworkSpecifier.Builder()
//                        .setSsid(networkSSID)
//                        .build();
//
//        final NetworkRequest request =
//                new NetworkRequest.Builder()
//                        .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
//                        .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_RESTRICTED)
//                        .setNetworkSpecifier(specifier)
//                        .build();
//
//
//        ConnectivityManager connectivityManager = (ConnectivityManager)
//                App.getInstance().getSystemService(Context.CONNECTIVITY_SERVICE);
//


//        Integer foundNetworkID = findNetworkInExistingConfig(wifiManager, config.SSID);
//        if (foundNetworkID != null) {
//            Log.i(TAG, "Removing old configuration for network " + config.SSID);
//            wifiManager.removeNetwork(foundNetworkID);
//            wifiManager.saveConfiguration();
//        }
//        int networkId = wifiManager.addNetwork(config);
//        if (networkId >= 0) {
//            // Try to disable the current network and start a new one.
//            if (wifiManager.enableNetwork(networkId, true)) {
//                Log.i(TAG, "Associating to network " + config.SSID);
//                wifiManager.saveConfiguration();
//            } else {
//                Log.w(TAG, "Failed to enable network " + config.SSID);
//            }
//        } else {
//            Log.w(TAG, "Unable to add network " + config.SSID);
//        }


//        wifiManager.addSuggestionConnectionStatusListener(new Executor() {
//            @Override
//            public void execute(Runnable runnable) {
//
//            }
//        }, new WifiManager.SuggestionConnectionStatusListener() {
//            @Override
//            public void onConnectionStatus(@NonNull WifiNetworkSuggestion wifiManager2, int i) {
//
//                wifiManager.enableNetwork(wifiManager2.getSubscriptionId(), true);
//                Toast.makeText(App.getInstance(), "Wifi connected.", Toast.LENGTH_SHORT).show();
//            }
//        });

//        wifiManager.addNetwork(config);


    }

    private static WifiConfiguration changeNetworkCommon(Barcode.WiFi wifiResult) {
        WifiConfiguration config = new WifiConfiguration();
        config.allowedAuthAlgorithms.clear();
        config.allowedGroupCiphers.clear();
        config.allowedKeyManagement.clear();
        config.allowedPairwiseCiphers.clear();
        config.allowedProtocols.clear();
        // Android API insists that an ascii SSID must be quoted to be correctly handled.
        config.SSID = quoteNonHex(wifiResult.getSsid());
//        config.hiddenSSID = wifiResult.isHidden();
        config.hiddenSSID = false;
        return config;
    }

    // Adding a WEP network
    private static void changeNetworkWEP(WifiManager wifiManager, Barcode.WiFi wifiResult) {
        WifiConfiguration config = changeNetworkCommon(wifiResult);
        config.wepKeys[0] = quoteNonHex(wifiResult.getPassword(), 10, 26, 58);
        config.wepTxKeyIndex = 0;
        config.allowedAuthAlgorithms.set(WifiConfiguration.AuthAlgorithm.SHARED);
        config.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
        config.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
        config.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
        config.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP40);
        config.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.WEP104);
        updateNetwork(wifiManager, config, wifiResult);
    }

    // Adding a WPA or WPA2 network
    private static void changeNetworkWPA(WifiManager wifiManager, Barcode.WiFi wifiResult) {
        WifiConfiguration config = changeNetworkCommon(wifiResult);
        // Hex passwords that are 64 bits long are not to be quoted.
        config.preSharedKey = quoteNonHex(wifiResult.getPassword(), 64);
        config.allowedAuthAlgorithms.set(WifiConfiguration.AuthAlgorithm.OPEN);
        config.allowedProtocols.set(WifiConfiguration.Protocol.WPA); // For WPA
        config.allowedProtocols.set(WifiConfiguration.Protocol.RSN); // For WPA2
        config.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK);
        config.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_EAP);
        config.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
        config.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
        config.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
        config.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
        updateNetwork(wifiManager, config, wifiResult);
    }

    // Adding an open, unsecured network
    private static void changeNetworkUnEncrypted(WifiManager wifiManager, Barcode.WiFi wifiResult) {
        WifiConfiguration config = changeNetworkCommon(wifiResult);
        config.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
        updateNetwork(wifiManager, config, wifiResult);
    }

    private static Integer findNetworkInExistingConfig(WifiManager wifiManager, String ssid) {
        Iterable<WifiConfiguration> existingConfigs = wifiManager.getConfiguredNetworks();
        if (existingConfigs != null) {
            for (WifiConfiguration existingConfig : existingConfigs) {
                String existingSSID = existingConfig.SSID;
                if (existingSSID != null && existingSSID.equals(ssid)) {
                    return existingConfig.networkId;
                }
            }
        }
        return null;
    }

    private static String quoteNonHex(String value, int... allowedLengths) {
        return isHexOfLength(value, allowedLengths) ? value : convertToQuotedString(value);
    }

    /**
     * Encloses the incoming string inside double quotes, if it isn't already quoted.
     *
     * @param s the input string
     * @return a quoted string, of the form "input".  If the input string is null, it returns null
     * as well.
     */
    private static String convertToQuotedString(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }
        // If already quoted, return as-is
        if (s.charAt(0) == '"' && s.charAt(s.length() - 1) == '"') {
            return s;
        }
        return '\"' + s + '\"';
    }

    /**
     * @param value          input to check
     * @param allowedLengths allowed lengths, if any
     * @return true if value is a non-null, non-empty string of hex digits, and if allowed lengths are given, has
     * an allowed length
     */
    private static boolean isHexOfLength(CharSequence value, int... allowedLengths) {
        if (value == null || !HEX_DIGITS.matcher(value).matches()) {
            return false;
        }
        if (allowedLengths.length == 0) {
            return true;
        }
        for (int length : allowedLengths) {
            if (value.length() == length) {
                return true;
            }
        }
        return false;
    }

}
