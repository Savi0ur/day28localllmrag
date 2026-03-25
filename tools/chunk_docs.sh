#!/bin/bash
INPUT_DIR="H:/AiCh/RagIndexer/input"
OUTPUT_FILE="H:/AiCh/LocalLlmChat2/app/src/main/assets/rag_index.json"

echo "[" > "$OUTPUT_FILE"
FIRST=true

for file in "$INPUT_DIR"/*.md; do
    filename=$(basename "$file" .md)

    awk -v source="$filename" -v first_ref="$FIRST" '
    BEGIN {
        chunk = ""
        first_global = (first_ref == "true") ? 1 : 0
        heading = ""
    }

    /^##? / {
        if (chunk != "" && length(chunk) > 50) {
            gsub(/\\/, "\\\\", chunk)
            gsub(/"/, "\\\"", chunk)
            gsub(/\t/, " ", chunk)
            gsub(/\r/, "", chunk)
            gsub(/\n/, "\\n", chunk)
            sub(/^(\\n)+/, "", chunk)
            sub(/(\\n)+$/, "", chunk)

            if (!first_global) printf ","
            printf "\n{\"text\":\"%s\",\"source\":\"%s\"}", chunk, source
            first_global = 0
        }
        heading = $0
        chunk = $0 "\n"
        next
    }

    {
        chunk = chunk $0 "\n"
        if (length(chunk) > 2000 && length(chunk) > 50) {
            gsub(/\\/, "\\\\", chunk)
            gsub(/"/, "\\\"", chunk)
            gsub(/\t/, " ", chunk)
            gsub(/\r/, "", chunk)
            gsub(/\n/, "\\n", chunk)
            sub(/^(\\n)+/, "", chunk)
            sub(/(\\n)+$/, "", chunk)

            if (!first_global) printf ","
            printf "\n{\"text\":\"%s\",\"source\":\"%s\"}", chunk, source
            first_global = 0
            chunk = heading "\n"
        }
    }

    END {
        if (chunk != "" && length(chunk) > 50) {
            gsub(/\\/, "\\\\", chunk)
            gsub(/"/, "\\\"", chunk)
            gsub(/\t/, " ", chunk)
            gsub(/\r/, "", chunk)
            gsub(/\n/, "\\n", chunk)
            sub(/^(\\n)+/, "", chunk)
            sub(/(\\n)+$/, "", chunk)

            if (!first_global) printf ","
            printf "\n{\"text\":\"%s\",\"source\":\"%s\"}", chunk, source
        }
    }
    ' "$file" >> "$OUTPUT_FILE"

    FIRST=false
done

echo -e "\n]" >> "$OUTPUT_FILE"

CHUNK_COUNT=$(grep -c '"text"' "$OUTPUT_FILE")
echo "Generated $CHUNK_COUNT chunks"
FILE_SIZE=$(wc -c < "$OUTPUT_FILE")
echo "File size: $FILE_SIZE bytes"
