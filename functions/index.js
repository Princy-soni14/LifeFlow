/**
 * Import function triggers from their respective submodules:
 *
 * const {onCall} = require("firebase-functions/v2/https");
 * const {onDocumentWritten} = require("firebase-functions/v2/firestore");
 *
 * See a full list of supported triggers at https://firebase.google.com/docs/functions


const {setGlobalOptions} = require("firebase-functions");
const {onRequest} = require("firebase-functions/https");
const logger = require("firebase-functions/logger");
 */
// For cost control, you can set the maximum number of containers that can be
// running at the same time. This helps mitigate the impact of unexpected
// traffic spikes by instead downgrading performance. This limit is a
// per-function limit. You can override the limit for each function using the
// `maxInstances` option in the function's options, e.g.
// `onRequest({ maxInstances: 5 }, (req, res) => { ... })`.
// NOTE: setGlobalOptions does not apply to functions using the v1 API. V1
// functions should each use functions.runWith({ maxInstances: 10 }) instead.
// In the v1 API, each function can only serve one request per container, so
// this will be the maximum concurrent request count.
//setGlobalOptions({ maxInstances: 10 });

// Create and deploy your first functions
// https://firebase.google.com/docs/functions/get-started

// exports.helloWorld = onRequest((request, response) => {
//   logger.info("Hello logs!", {structuredData: true});
//   response.send("Hello from Firebase!");
// });
const { setGlobalOptions } = require("firebase-functions");
const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const admin = require("firebase-admin");

admin.initializeApp();

// Optional (already there)
setGlobalOptions({ maxInstances: 10 });

/**
 * 🔥 AUTO NOTIFICATION FUNCTION
 */
exports.notifyAdminOnTransfer = onDocumentCreated(
  "blood_transfers/{transferId}",
  async (event) => {

    const data = event.data.data();

    const source = data.sourceBankId || "Unknown";
    const dest = data.destBankId || "Unknown";
    const units = data.units || 0;

    const message = {
      notification: {
        title: "New Transfer Request",
        body: `From ${source} → ${dest} (${units} units)`
      },
      topic: "admin"
    };

    try {
      await admin.messaging().send(message);
      console.log("✅ Notification sent");
    } catch (error) {
      console.error("❌ Error sending notification:", error);
    }
  }
);