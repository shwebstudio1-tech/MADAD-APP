const VALID_MEDIA_ID = /^[a-zA-Z0-9._-]{1,128}$/;

const LABEL_MAP = {
  cnic: "CNIC Front / ID Card",
  cnic_front: "CNIC Front",
  cnic_back: "CNIC Back",
  selfie: "Live Selfie",
  proof: "Skill / Work Proof",
  certificate: "Certificate"
};

/**
 * Parses provider.kycDocRef values in either format:
 * - "media:cnic=<id>|selfie=<id>|proof=<id>"
 * - "id1|id2" or "id1,id2"
 * Returns an array of { key, label, mediaId }.
 */
export function parseKycDocRef(raw) {
  const input = String(raw || "").trim();
  if (!input) return [];

  const body = input.toLowerCase().startsWith("media:") ? input.slice(6).trim() : input;
  if (!body) return [];

  const seen = new Set();
  const results = [];

  for (const part of body.split(/[|,]/)) {
    const token = part.trim();
    if (!token) continue;

    let key = "doc";
    let mediaId = token;

    const eqIndex = token.indexOf("=");
    if (eqIndex > 0) {
      key = token.slice(0, eqIndex).trim().toLowerCase();
      mediaId = token.slice(eqIndex + 1).trim();
    }

    if (!VALID_MEDIA_ID.test(mediaId)) continue;
    if (seen.has(mediaId)) continue;
    seen.add(mediaId);

    const label = LABEL_MAP[key] || (key === "doc" ? `Document ${results.length + 1}` : key.toUpperCase());
    results.push({ key, label, mediaId });
  }

  return results;
}
