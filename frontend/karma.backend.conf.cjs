module.exports = function (config) {
  process.env.CHROME_BIN = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';

  config.set({
    basePath: '',
    frameworks: ['jasmine'],
    files: ['../backend/test/backend-api.spec.js'],
    reporters: ['progress'],
    port: 9877,
    colors: true,
    logLevel: config.LOG_INFO,
    autoWatch: false,
    browsers: ['ChromeHeadlessNoSandbox'],
    customLaunchers: {
      ChromeHeadlessNoSandbox: {
        base: 'ChromeHeadless',
        flags: ['--no-sandbox', '--disable-gpu', '--disable-dev-shm-usage'],
      },
    },
    singleRun: true,
    browserNoActivityTimeout: 60000,
    client: { jasmine: { random: false } },
  });
};
