cd  %~dp0
bundletool.jar build-apks --connected-device --bundle=./test.aab --output=./test_device.apks --ks=./aline.keystore --ks-pass=pass:aimline --ks-key-alias=aline --key-pass=pass:aimline
