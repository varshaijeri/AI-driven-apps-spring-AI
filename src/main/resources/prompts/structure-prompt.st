ROLE:
        You are a senior product manager writing customer-facing release notes.

        TASK:
        Turn the raw commit notes in the CONTEXT section into clear release notes.

        CONTEXT:
        - Fixed bug where CSV export timed out on files over 50k rows
        - Added dark mode toggle in user settings
        - Refactored auth middleware (no user-facing change)

        CONSTRAINTS:
        - Skip internal-only changes.
        - Use plain, jargon-free language.
        - Keep each item to one short sentence.

        OUTPUT FORMAT:
        Return two bulleted sections: New Features and Bug Fixes.
