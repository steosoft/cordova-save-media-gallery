/**
 * @file saveMediaGallery PhoneGap/Cordova plugin
 * @author Alejandro Gómez <agommor@gmail.com>
 * @author Tommy-Carlos Williams
 * @author Simba Zhang <solderzzc@gmail.com>
 * @author StefanoMagrassi <stefano.magrassi@gmail.com>
 * @author Adam Wieckowski <adam.wieckowski@steosoft.pl>
 * @copyright Alejandro Gómez - 2016. All rights reserved.
 * @license MIT
 */

var exec = require('cordova/exec');

// Consts
var SERVICE = 'SaveMediaGallery';
var SAVE_BASE64_IMAGE_ACTION = 'saveImageDataToLibrary';
var SAVE_VIDEO_ACTION = 'saveVideoToLibrary';
var REMOVE_IMAGE_ACTION = 'removeImageFromLibrary';
var DEFAULTS = {prefix: 'img_', mediaScanner: true, format: 'JPG', quality: 100, subfolder: null, video_prefix: 'vid_'};


var MediaSaver = function () {

};


/**
 * Constants.
 */
MediaSaver.FORMAT_JPG = 'jpg';
MediaSaver.FORMAT_PNG = 'png';

/**
 * Saves base64 data as image.
 * @public
 * @param  {string}   [options]
 * JSON information of the image:
 *  data: Base64 img.
 *  prefix: String
 *  format: 'JPG' or 'PNG' - defaults to 'JPG'
 *  mediaScanner: BOOLEAN. If true, the image will be created in the temporal directory. Otherwise the image will
 *    be created in the photo album. - defaults to true
 *  quality: FLOAT (from 0 to 100). - defaults to 100
 *  subfolder: String. If specified, the image will be created in a subfolder of the photo album. The subfolder will be created if it doesn't exist. - defaults to null
 * @param  {function} [success]
 * @param  {function} [fail]
 * @return The path of the file.
 */

MediaSaver.prototype.saveBase64Image = function (options, success, fail) {
  var actionArgs = prepareSaveBase64Args(options);

  return exec(ok(success), error(fail), SERVICE, SAVE_BASE64_IMAGE_ACTION, actionArgs);
};

/**
 * Saves a video to the gallery.
 * @public
 * @param {string}   [options]
 * JSON information of the video:
 *  videoPath: Video location.
 *  prefix: String
 *  mediaScanner: BOOLEAN. If true, the video will be created in the temporal directory. Otherwise the video will
 *     be created in the video album. - defaults to true
 *  subfolder: String. If specified, the video will be created in a subfolder of the video album. The subfolder will be created if it doesn't exist. - defaults to null
 * @param {function} [success]
 * @param {function} [fail] 
 * @returns The path of the file.
 */
MediaSaver.prototype.saveVideo = function (options, success, fail) {
  var actionArgs = prepareSaveVideoArgs(options);

  return exec(ok(success), error(fail), SERVICE, SAVE_VIDEO_ACTION, actionArgs);
}

/**
 * Remove an image from a given path.
 * @public
 * @param  {string}   [options]
 * JSON information of the image:
 *  data: Image location.
 * @param  {function} [success]
 * @param  {function} [fail]
 * @return
 */

MediaSaver.prototype.removeImage = function (options, success, fail) {
  var actionArgs = prepareRemoveImageArgs(options);

  return exec(ok(success), error(fail), SERVICE, REMOVE_IMAGE_ACTION, actionArgs);
};

/**
 * Gets success callback if it is defined and not null.
 * Otherwise returns a simple console.log.
 * @private
 * @param  {[function|undefined|null]} success
 * @return {function}
 */
function ok(success) {
  if (typeof success !== 'function') {
    return console.log;
  }

  return success;
}

/**
 * Gets fail callback if it is defined and not null.
 * Otherwise returns a simple console.error.
 * @private
 * @param  {[function|undefined|null]} fail
 * @return {function}
 */
function error(fail) {
  if (typeof fail !== 'function') {
    return console.error;
  }

  return fail;
}

/**
 * Prepares parameters to pass to Service's Action.<br/>
 * Sort options value in order to match "arguments" proto.
 * @private
 * @param  {object} options - Options object
 * @return {array}  Arguments array. The elements will be ordered: [filePath]
 */
function prepareRemoveImageArgs(options) {
  var args = [];

  // checking options
  if (!options) {
    options = {};
  }

  // preparing data information
  if (!options.data) {
    options.data = '';
  }
  // preparing base64 string
  options.data = options.data.replace('file://', '').replace('file:/', '/');
  args.push(options.data);

  return args;
}

/**
 * Prepares parameters to pass to Service's Action.<br/>
 * Sort options value in order to match "arguments" proto.
 * @private
 * @param  {object} options - Options object
 * @return {array}  Arguments array. The elements will be ordered: [base64String, filePrefix, mediaScannerEnabled, format, quality, subfolder]
 */
function prepareSaveBase64Args(options) {
  var args = [];

  // checking options
  if (!options) {
    options = {};
  }

  // preparing data information
  if (!options.data) {
    options.data = '';
  }
  // preparing base64 string
  options.data = options.data.replace(/data:image\/png;base64,/, '').replace(/data:image\/jpeg;base64,/, '').replace(
    /data:image\/jpg;base64,/, '');
  args.push(options.data);

  // preparing prefix
  if (!options.prefix) {
    options.prefix = DEFAULTS.prefix;
  }
  args.push(options.prefix);

  // preparing mediaScanner
  if (options.mediaScanner === undefined || options.mediaScanner === null) {
    options.mediaScanner = DEFAULTS.mediaScanner;
  }
  args.push(options.mediaScanner);

  // preparing format
  if (!options.format) {
    options.format = DEFAULTS.format;
  }
  args.push(options.format);

  // preparing quality
  if (!options.quality || (!isNaN(options.quality) && options.quality <= 0)) {
    options.quality = DEFAULTS.quality;
  }
  args.push(options.quality);

  // preparing subfolder
  if (!options.subfolder) {
    options.subfolder = DEFAULTS.subfolder;
  }
  args.push(options.subfolder);

  return args;
}

/**
 * Prepares parameters to pass to Service's Action.<br/>
 * Sort options value in order to match "arguments" proto.
 * @private
 * @param  {object} options - Options object
 * @return {array}  Arguments array. The elements will be ordered: [videoPath, filePrefix, mediaScannerEnabled, subfolder]
 */
function prepareSaveVideoArgs(options) {
  var args = [];
  
  // checking options
  if (!options) {
    options = {};
  }

  // preparing videoPath information
  if (!options.videoPath) {
    options.videoPath = '';
  }
  // preparing videoPath string
  options.videoPath = options.videoPath.replace('file://', '').replace('file:/', '/');
  args.push(options.videoPath);

  // preparing prefix
  if (!options.prefix) {
    options.prefix = DEFAULTS.video_prefix;
  }
  args.push(options.prefix);

  // preparing mediaScanner
  if (options.mediaScanner === undefined || options.mediaScanner === null) {
    options.mediaScanner = DEFAULTS.mediaScanner;
  }
  args.push(options.mediaScanner);

  // preparing subfolder
  if (!options.subfolder) {
    options.subfolder = DEFAULTS.subfolder;
  }
  args.push(options.subfolder);

  return args;
}

window.MediaSaver = MediaSaver;
window.mediaSaver = new MediaSaver();
module.exports = new MediaSaver();
