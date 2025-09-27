# Disposable Inbox Integration for OTP Automation

This utility class provides methods to create a Mailinator inbox, poll for the OTP email, and extract the OTP code for use in automated signup tests.

- Uses Mailinator public API (no API key required for public inboxes)
- Assumes OTP is a 6-digit code in the email body
- For private inboxes or more robust use, MailSlurp or Mailinator API key can be added

Usage:
- Generate a unique email: <unique>@mailinator.com
- After triggering signup, call fetchOtpCode(email) to retrieve the OTP
