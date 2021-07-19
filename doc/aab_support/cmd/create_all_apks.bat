cd  %~dp0
bundletool.jar build-apks --bundle=./test.aab --output=./test_all.apks --ks=./aline.keystore --ks-pass=pass:aimline --ks-key-alias=aline --key-pass=pass:aimline
