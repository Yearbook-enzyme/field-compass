{ pkgs ? import <nixpkgs> {
    config.allowUnfree = true;
    config.android_sdk.accept_license = true;
  }
}:

let
  androidComposition = pkgs.androidenv.composeAndroidPackages {
    platformVersions = [ "35" ];
    buildToolsVersions = [ "35.0.0" ];
    abiVersions = [ "x86_64" "arm64-v8a" ];

    includeEmulator = true;
    includeSystemImages = true;
    systemImageTypes = [ "google_apis" ];
  };

  androidSdk = androidComposition.androidsdk;
in
pkgs.mkShell {
  packages = with pkgs; [
    androidSdk
    android-tools
    jdk17
    gradle
    kotlin

    git
    gh
    just
    jq
    sqlite
    ripgrep
    fd

    uv
  ];

  ANDROID_HOME = "${androidSdk}/libexec/android-sdk";
  ANDROID_SDK_ROOT = "${androidSdk}/libexec/android-sdk";
  JAVA_HOME = "${pkgs.jdk17.home}";

  shellHook = ''
    echo "Field Compass dev shell loaded"
    echo "ANDROID_HOME=$ANDROID_HOME"
  '';
}
