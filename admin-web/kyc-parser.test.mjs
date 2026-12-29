import test from "node:test";
import assert from "node:assert/strict";
import { parseKycDocRef } from "./kyc-parser.mjs";

test("parses modern media: prefixed KYC reference with labels", () => {
  const parsed = parseKycDocRef("media:cnic=kyc_123|selfie=self_456|proof=prf_789");
  assert.equal(parsed.length, 3);
  assert.deepEqual(parsed[0], { key: "cnic", label: "CNIC Front / ID Card", mediaId: "kyc_123" });
  assert.deepEqual(parsed[1], { key: "selfie", label: "Live Selfie", mediaId: "self_456" });
  assert.deepEqual(parsed[2], { key: "proof", label: "Skill / Work Proof", mediaId: "prf_789" });
});

test("parses legacy comma and pipe separated IDs", () => {
  const parsed = parseKycDocRef("asset_a, asset_b | asset_a");
  assert.equal(parsed.length, 2);
  assert.equal(parsed[0].mediaId, "asset_a");
  assert.equal(parsed[1].mediaId, "asset_b");
});

test("rejects invalid characters and empty values", () => {
  assert.deepEqual(parseKycDocRef(""), []);
  assert.deepEqual(parseKycDocRef("media:"), []);
  assert.deepEqual(parseKycDocRef("media:cnic=../evil/path|selfie=valid_1"), [
    { key: "selfie", label: "Live Selfie", mediaId: "valid_1" }
  ]);
});
