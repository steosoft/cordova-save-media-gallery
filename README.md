This is a fork of [agomezmoron/cordova-save-image-gallery](https://github.com/agomezmoron/cordova-save-image-gallery) updated to work with Android >= 10 and to add new method to save video to gallery.
Works only with Android.

# Cordova saveMediaGallery Plugin

This plugin (based on [devgeeks/Canvas2ImagePlugin](http://github.com/devgeeks/Canvas2ImagePlugin)) allows you to save base64 data as a png/jpg image into the device (Android Gallery) or to copy video from path to Android Gallery.

The plugin is a kind of fork of the [Nexxa/cordova-base64-to-gallery/](http://github.com/Nexxa/cordova-base64-to-gallery) but with a cleaner history and some extra features - like supporting saving into JPG, sending parameters in an easier way, etc.

## Alerts

## Usage (saveBase64Image)
Call the `window.mediaSaver.saveBase64Image()` method using success and error callbacks and the passing the image's base64 in the options JSON:

### Methods
#### `window.mediaSaver.saveBase64Image(options [,success, fail])`

Param       | Type       | Default           | Description
----------- | ---------- | ----------------- | ------------------
**options** | *object*   | \*see below       | options
**success** | *function* | **console.log**   | success callback
**fail**    | *function* | **console.error** | fail callback

#### Available options

##### `data`
Base64 input String.

##### `prefix`
Saved file name prefix. Only works in Android and WP8.

**Default**: "img_"

##### `mediaScanner`
Android Media Scanner after file creation enabled or not. Only works in Android!

**Default**: true

##### `format`
Format to save the image. Allowed values 'JPG' and 'PNG'.

**Default**: JPG

##### `quality`
Quality of the saved image. If you want to reduce the quality of the image, you are allow to do it. The value should be a number from 1 to 100.

**Default**: 100

##### `subfolder`
If specified, the image will be created in a subfolder of the photo album. The subfolder will be created if it doesn't exist.
Supported only in Android.

**Default**: null

### Example

```javascript
function onDeviceReady() {
    var params = {data: base64String, prefix: 'myPrefix_', format: 'JPG', quality: 80, mediaScanner: true, subfolder: 'MyAppName'};
    window.mediaSaver.saveBase64Image(params,
        function (filePath) {
          console.log('File saved on ' + filePath);
        },
        function (msg) {
          console.error(msg);
        }
      );
}
```

## Usage (saveVideo)
Call the `window.mediaSaver.saveVideo()` method using success and error callbacks and the passing the video path in the options JSON:

### Methods
#### `window.mediaSaver.saveVideo(options [,success, fail])`

Param       | Type       | Default           | Description
----------- | ---------- | ----------------- | ------------------
**options** | *object*   | \*see below       | options
**success** | *function* | **console.log**   | success callback
**fail**    | *function* | **console.error** | fail callback

#### Available options

##### `videoPath`
path for the internal app folder with mp4 video to copy.

##### `prefix`
Saved file name prefix. Only works in Android and WP8.

**Default**: "img_"

##### `mediaScanner`
Android Media Scanner after file creation enabled or not. Only works in Android!

**Default**: true

##### `subfolder`
If specified, the video will be created in a subfolder of the photo album. The subfolder will be created if it doesn't exist.

**Default**: null

### Example

```javascript
function onDeviceReady() {
    var params = {videoPath: 'file://......./myVideo.mp4', prefix: 'myPrefix_', mediaScanner: true, subfolder: 'MyAppName'};
    window.mediaSaver.saveVideo(params,
        function (filePath) {
          console.log('File saved on ' + filePath);
        },
        function (msg) {
          console.error(msg);
        }
      );
}
```

## Usage (removeImageFromLibrary)
Call the `window.mediaSaver.removeImageFromLibrary()` method using success and error callbacks and the passing the image URL in the options JSON:

### Methods
#### `window.mediaSaver.removeImageFromLibrary(options [,success, fail])`

Param       | Type       | Default           | Description
----------- | ---------- | ----------------- | ------------------
**options** | *object*   | \*see below       | options
**success** | *function* | **console.log**   | success callback
**fail**    | *function* | **console.error** | fail callback

#### Available options

##### `data`
File path input String.

### Example

```javascript
function onDeviceReady() {
    var params = {data: "/data/data/test.png"};
    window.mediaSaver.removeImageFromLibrary(params,
        function (filePath) {
          console.log('File removed from ' + filePath);
        },
        function (msg) {
          console.error(msg);
        }
      );
}
```

## Authors and contributors
- [Tommy-Carlos Williams](http://github.com/devgeeks)
- [Simba Zhang](http://github.com/solderzzc)
- [StefanoMagrassi](http://github.com/StefanoMagrassi)
- [Alejandro Gomez](http://github.com/agomezmoron)
- [Bastian Meier](http://github.com/bastian-meier)
- [Adam Wieckowski](https://github.com/steosoft)
