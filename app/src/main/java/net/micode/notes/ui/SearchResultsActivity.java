package net.micode.notes.ui;

import android.app.LoaderManager;
import android.app.SearchManager;
import android.content.CursorLoader;
import android.content.Intent;
import android.content.Loader;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import net.micode.notes.R;
import net.micode.notes.data.Notes;

public class SearchResultsActivity extends LocalizedActivity
        implements LoaderManager.LoaderCallbacks<Cursor> {
    private String query;
    private SimpleCursorAdapter results;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Intent intent = getIntent();
        if (intent == null) {
            finish();
            return;
        }
        // Android sends suggestion clicks and submitted queries to the same activity.
        if (Intent.ACTION_VIEW.equals(intent.getAction())) {
            openSuggestion(intent);
            finish();
            return;
        }

        query = intent.getStringExtra(SearchManager.QUERY);
        if (TextUtils.isEmpty(query)) {
            finish();
            return;
        }

        setTitle(R.string.search_label);
        setContentView(R.layout.search_results);
        ListView list = findViewById(android.R.id.list);
        results = new SimpleCursorAdapter(this, R.layout.search_result_item, null,
                new String[] { SearchManager.SUGGEST_COLUMN_TEXT_1 },
                new int[] { android.R.id.text1 }, 0);
        list.setAdapter(results);
        list.setOnItemClickListener((parent, view, position, id) ->
                openNote(Long.toString(id), query));
        getLoaderManager().initLoader(0, null, this);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent == null) {
            return;
        }
        if (Intent.ACTION_VIEW.equals(intent.getAction())) {
            openSuggestion(intent);
            return;
        }
        String nextQuery = intent.getStringExtra(SearchManager.QUERY);
        if (TextUtils.isEmpty(nextQuery)) {
            return;
        }
        setIntent(intent);
        query = nextQuery;
        setTitle(R.string.search_label);
        getLoaderManager().restartLoader(0, null, this);
    }

    private void openSuggestion(Intent intent) {
        String noteId = intent.getStringExtra(SearchManager.EXTRA_DATA_KEY);
        if (!TextUtils.isEmpty(noteId)) {
            openNote(noteId, intent.getStringExtra(SearchManager.USER_QUERY));
        }
    }

    private void openNote(String id, String keyword) {
        startActivity(new Intent(this, NoteEditActivity.class)
                .setAction(Intent.ACTION_VIEW)
                .putExtra(SearchManager.EXTRA_DATA_KEY, id)
                .putExtra(SearchManager.USER_QUERY, keyword));
    }

    @Override
    public Loader<Cursor> onCreateLoader(int id, Bundle args) {
        Uri uri = new Uri.Builder().scheme("content").authority(Notes.AUTHORITY)
                .appendPath("search").appendQueryParameter("pattern", query).build();
        return new CursorLoader(this, uri, null, null, null, null);
    }

    @Override
    public void onLoadFinished(Loader<Cursor> loader, Cursor cursor) {
        results.swapCursor(cursor);
        int count = results.getCount();
        setTitle(R.string.menu_search);
        TextView summary = findViewById(R.id.search_summary);
        summary.setText(getResources().getQuantityString(R.plurals.search_results_title,
                count, count, query));
    }

    @Override
    public void onLoaderReset(Loader<Cursor> loader) {
        results.swapCursor(null);
    }
}
