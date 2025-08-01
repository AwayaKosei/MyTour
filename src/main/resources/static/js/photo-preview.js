/**
 * 各種要素の取得
 */ 
const preview = document.getElementById('upfile-preview');
const upfile = document.getElementById('upfile');
const upfileLabel = document.getElementById('upfile-label');
const tempFileNameInput = document.getElementById('temp-file-name-input');
const unselectImageButton = document.getElementById('unselect-image-button');

/**
 * 関数の定義
 */ 

// 画像ファイルの一時アップロード
// photo/tempフォルダにアップされた一時ファイルの名前を返す
async function uploadTempPhoto(file) {
	// ファイルを一時アップロード用エンドポイントにPOST送信
	const formData = new FormData();
	formData.append('upfile', file);
	const res = await fetch('http://localhost:8080/admin/tours/upload-temp-image', {
		method: 'POST',
		body: formData
	});

	// リネームされたファイル名を返す
	return await res.text();
}

// プレビューを表示する要素をクリアする
function clearPreviewElement() {
	// プレビュー表示をクリア
	preview.innerHTML = '';
	preview.classList.remove('mt-3');

	// 画像選択ボタンのラベルを変更
	upfileLabel.textContent = '画像を選択';
	
	// 画像選択解除ボタンを非表示にする
	unselectImageButton.classList.add('is-hidden');
	
	// 内部データのリセット
	tempFileNameInput.value = '';
	upfile.value = '';
}

// プレビュー画像を表示する
async function displayPreviewImage(file) {
	// 画像の一時アップロード
	const tempFileName = await uploadTempPhoto(file);

	// 隠しフォーム部品に画像ファイル名をセット
	tempFileNameInput.value = tempFileName;

	// プレビューを一度クリアする
	preview.innerHTML = '';

	// img要素の生成と表示
	const img = document.createElement('img');
	img.src = '/photos/temp/' + tempFileName;
	preview.append(img);
	preview.classList.add('mt-3');

	// 画像選択ボタンのラベルを変更
	upfileLabel.textContent = '別の画像を選択';
	
	// 画像選択解除ボタンを表示する
	unselectImageButton.classList.remove('is-hidden');
}


/**
 * ボタン押下時のイベント処理
 */ 

// ファイル選択の解除
unselectImageButton.addEventListener('click', () => {
	clearPreviewElement();
});

// ファイル選択時にプレビューを表示
upfile.addEventListener('change', async (event) => {
	// ファイルの取得
	const file = event.target.files[0];

	// ファイルに不備がある場合、プレビューを変更しない
	if (!file) {
		console.log('ファイル未選択');
		return;
	}

	if (!file.type.startsWith('image/')) {
		console.log('画像ファイルではない');
		return;
	}

	// プレビューを表示
	await displayPreviewImage(file);
});